package com.xdp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.BiddingEvaluationDto;
import com.xdp.dto.BiddingEvaluationItemDto;
import com.xdp.dto.CurrencyDto;
import com.xdp.dto.VendorDto;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.HttpUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Tự động đẩy giá về ngân hàng giá từ các luồng nghiệp vụ:
 * <ul>
 *   <li>Mua sắm trực tiếp: báo giá NCC được duyệt ⇒ giá thị trường (1); Hồ sơ chào giá chỉ định được duyệt ⇒ bản ghi của
 *       NCC được chỉ định chuyển thành giá chọn thầu (2).</li>
 *   <li>Chào hàng cạnh tranh: báo giá chào hàng cạnh tranh được duyệt ⇒ giá thị trường (1); Đánh giá HSCG được duyệt ⇒
 *       bản ghi của NCC được chọn (theo từng hàng, vòng đánh giá cuối) chuyển thành giá chọn thầu (2), giá theo bảng chọn.</li>
 *   <li>Đấu thầu: HSDT được duyệt kết quả đánh giá (Đánh giá HSDT/HSCG) ⇒ giá thị trường (1) theo đơn giá vật tư +
 *       thi công trong HSDT; Báo cáo thẩm định KQLCNT được duyệt ⇒ bản ghi của nhà thầu trúng (theo từng phần) chuyển
 *       thành giá chọn thầu (2).</li>
 *   <li>Kho: phiếu nhập kho được duyệt bên scm-inv bắn sự kiện Kafka ⇒ giá nhập kho (5), mỗi NCC + hàng + ĐVT một bản ghi.</li>
 * </ul>
 *
 * <p>Bản ghi tự động đánh dấu {@link PriceBank#getSourceType()}; một gói + NCC + hàng chỉ có một bản ghi mỗi loại nguồn
 * (báo giá phiên bản mới được duyệt thì cập nhật lại). Lỗi đẩy giá chỉ ghi log, không chặn việc phê duyệt.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PriceBankSyncService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final PriceBankRepository priceBankRepository;
    private final SupplierQuotationRepository supplierQuotationRepository;
    private final SupplierQuotationItemRepository supplierQuotationItemRepository;
    private final CompetitiveQuotationRepository competitiveQuotationRepository;
    private final CompetitiveQuotationItemRepository competitiveQuotationItemRepository;
    private final CompetitiveEvaluationSelectionRepository competitiveEvaluationSelectionRepository;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final SystemConfigService systemConfigService;
    private final SystemConfigRepository systemConfigRepository;
    /** Lazy: BiddingEvaluationService phụ thuộc BiddingDocumentV2Service (vòng phụ thuộc). */
    private final ObjectProvider<BiddingEvaluationService> biddingEvaluationService;
    private final TenantManager tenantManager;
    private final CallMdService callMdService;
    private final ItemCatalogV2Service itemCatalogV2;
    private final UnitNameResolver unitNameResolver;

    @Value("${nspace.service.tenantVendor:ebiding-public-tenant}")
    private String tenantVendor;

    // ───────────────────────────── Mua sắm trực tiếp ─────────────────────────────

    /** Báo giá NCC (mua sắm trực tiếp) được duyệt ⇒ giá thị trường. */
    public void onSupplierQuotationApproved(Long cid, Long quotationId) {
        safely("báo giá NCC " + quotationId, () -> supplierQuotationRepository
                .findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, quotationId)
                .ifPresent(q -> pushQuotation(cid, PriceBank.SOURCE_SUPPLIER_QUOTATION, q.getBiddingPackageCode(),
                        q.getVendorCode(), q.getQuotationCode(), q.getEffectiveDate(), supplierLines(cid, q), false)));
    }

    /** Hồ sơ chào giá chỉ định được duyệt ⇒ giá của NCC được chỉ định thành giá chọn thầu. */
    public void onDirectPurchaseSelectionApproved(Long cid, Long selectedQuotationId) {
        if (selectedQuotationId == null) return;
        safely("HSCG chỉ định, báo giá " + selectedQuotationId, () -> supplierQuotationRepository
                .findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, selectedQuotationId)
                .ifPresent(q -> pushQuotation(cid, PriceBank.SOURCE_SUPPLIER_QUOTATION, q.getBiddingPackageCode(),
                        q.getVendorCode(), q.getQuotationCode(), q.getEffectiveDate(), supplierLines(cid, q), true)));
    }

    private List<Line> supplierLines(Long cid, SupplierQuotation q) {
        return supplierQuotationItemRepository.findAllByQuotationCodeAndCompanyId(q.getQuotationCode(), cid).stream()
                .filter(i -> !Objects.equals(i.getStatus(), 0))
                .map(i -> new Line(i.getItemCode(), i.getSalePrice(), null, i.getCurrencyCode()))
                .toList();
    }

    // ───────────────────────────── Chào hàng cạnh tranh ─────────────────────────────

    /** Báo giá chào hàng cạnh tranh được duyệt ⇒ giá thị trường. */
    public void onCompetitiveQuotationApproved(Long cid, Long quotationId) {
        safely("báo giá cạnh tranh " + quotationId, () -> competitiveQuotationRepository
                .findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, quotationId)
                .ifPresent(q -> pushQuotation(cid, PriceBank.SOURCE_COMPETITIVE_QUOTATION, q.getBiddingPackageCode(),
                        q.getVendorCode(), q.getQuotationCode(), q.getEffectiveDate(), competitiveLines(cid, q), false)));
    }

    private List<Line> competitiveLines(Long cid, CompetitiveQuotation q) {
        return competitiveQuotationItemRepository.findAllByQuotationCodeAndCompanyId(q.getQuotationCode(), cid).stream()
                .filter(i -> !Objects.equals(i.getStatus(), 0))
                // NCC chào hàng thay thế ⇒ giá thuộc về mã thay thế
                .map(i -> new Line(isBlank(i.getItemCodeReplace()) ? i.getItemCode() : i.getItemCodeReplace(),
                        i.getSalePrice(), null, i.getCurrencyCode()))
                .toList();
    }

    /**
     * Đánh giá HSCG (chào hàng cạnh tranh) được duyệt ⇒ với từng hàng, NCC được chọn ở vòng đánh giá cuối có giá chọn
     * thầu = đơn giá trong bảng chọn NCC. ĐVT/tiền tệ lấy theo báo giá mới nhất của chính NCC đó.
     */
    public void onCompetitiveEvaluationApproved(Long cid, CompetitiveEvaluation evaluation) {
        safely("đánh giá cạnh tranh " + evaluation.getId(), () -> {
            // Mỗi hàng lấy dòng của vòng đánh giá lớn nhất
            Map<String, CompetitiveEvaluationSelection> lastStep = new LinkedHashMap<>();
            for (CompetitiveEvaluationSelection s : competitiveEvaluationSelectionRepository
                    .findAllByEvaluationIdAndCompanyId(evaluation.getId(), cid)) {
                if (Objects.equals(s.getStatus(), 0) || isBlank(s.getSelectedVendorCode())) continue;
                String code = isBlank(s.getItemCodeReplace()) ? s.getItemCode() : s.getItemCodeReplace();
                if (isBlank(code)) continue;
                lastStep.merge(code, s, (a, b) -> step(b) >= step(a) ? b : a);
            }
            Map<String, List<Line>> linesByVendor = new LinkedHashMap<>();
            lastStep.forEach((code, s) -> linesByVendor.computeIfAbsent(s.getSelectedVendorCode(), k -> new ArrayList<>())
                    .add(new Line(code, s.getUnitPrice(), null, null)));

            List<CompetitiveQuotation> quotations = competitiveQuotationRepository
                    .findAllByCompanyIdAndBiddingPackageCodeAndStatusNot(cid, evaluation.getBiddingPackageCode(), 0);
            linesByVendor.forEach((vendorCode, lines) -> {
                CompetitiveQuotation latest = quotations.stream()
                        .filter(q -> vendorCode.equals(q.getVendorCode()))
                        .max(Comparator.comparing(q -> q.getQuoteVersion() == null ? 0 : q.getQuoteVersion()))
                        .orElse(null);
                Map<String, String> currencyByItem = new HashMap<>();
                if (latest != null) {
                    competitiveLines(cid, latest).forEach(l -> currencyByItem.putIfAbsent(l.itemCode(), l.currencyCode()));
                }
                List<Line> withCurrency = lines.stream()
                        .map(l -> new Line(l.itemCode(), l.materialPrice(), null, currencyByItem.get(l.itemCode())))
                        .toList();
                pushQuotation(cid, PriceBank.SOURCE_COMPETITIVE_QUOTATION, evaluation.getBiddingPackageCode(), vendorCode,
                        latest != null ? latest.getQuotationCode() : evaluation.getCode(), Instant.now(), withCurrency, true);
            });
        });
    }

    private static int step(CompetitiveEvaluationSelection s) {
        return s.getStep() == null ? 1 : s.getStep();
    }

    // ───────────────────────────── Đấu thầu ─────────────────────────────

    /** Một dòng chào giá trong HSDT (đọc sẵn ở tenant cổng NCC). */
    public record BidLine(String biddingPackageItemId, Double materialPrice, Double materialTax,
                          Double constructionPrice, Double constructionTax) {
    }

    /**
     * HSDT của một nhà thầu được duyệt kết quả đánh giá (màn Đánh giá HSDT/HSCG) ⇒ giá thị trường (1) theo đơn giá vật
     * tư + thi công/dịch vụ trong HSDT. Callback workflow của HSDT chạy với công ty cổng NCC ({@code portalCid}) ở tenant
     * cổng NCC ⇒ tra ra công ty chủ đầu tư rồi chuyển sang tenant đó để ghi; trả lại tenant cũ khi xong.
     */
    public void onBidEvaluationApproved(Long portalCid, String packageCode, String vendorCode, String evaluationCode,
                                        List<BidLine> bidLines) {
        String previousTenant = tenantManager.getCurrentTenant().get();
        try {
            safely("HSDT " + evaluationCode, () -> {
                Long cid = resolveBuyerCompany(portalCid, packageCode);
                if (cid == null) {
                    log.warn("Ngân hàng giá: HSDT {} — không xác định được công ty chủ đầu tư của gói {} (cid cổng NCC={})",
                            evaluationCode, packageCode, portalCid);
                    return;
                }
                BiddingPackage pkg = biddingPackageRepository
                        .findByCompanyIdAndCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE).orElseThrow();
                List<BiddingPackageItem> pkgItems = biddingPackageItemRepository
                        .findByCompanyIdAndBiddingPackageCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE);
                Map<String, BidLine> bid = new HashMap<>();
                bidLines.forEach(b -> {
                    if (b.biddingPackageItemId() != null) bid.put(b.biddingPackageItemId(), b);
                });
                pushBidding(cid, pkg, vendorCode, linesFromBid(pkg, pkgItems, null, bid), evaluationCode, false);
            });
        } finally {
            restoreTenant(previousTenant);
        }
    }

    /**
     * Báo cáo thẩm định KQLCNT ({@code EVALUATE_BRIEF_REPORT}) được duyệt ⇒ bản ghi của nhà thầu trúng (theo từng phần
     * trong "Kiến nghị nhà thầu trúng thầu") chuyển thành giá chọn thầu (2). Nhà thầu trúng chưa có bản ghi (HSDT duyệt
     * trước khi có tính năng / đẩy lỗi) ⇒ đọc HSDT và ghi luôn giá chọn thầu.
     */
    public void onAppraisalReportApproved(Long cid, DocumentAppraisalReport report) {
        if (!"EVALUATE_BRIEF_REPORT".equals(report.getType())) return;
        Long reportId = report.getId();
        String packageCode = report.getBiddingPackageCode();
        String proposeContractor = report.getProposeContractor();
        // Có thể phải đọc HSDT (chuyển tenant) ⇒ không chạy trong transaction đang mở của người gọi
        afterCommit(() -> promoteBiddingWinners(cid, reportId, packageCode, proposeContractor));
    }

    private void promoteBiddingWinners(Long cid, Long reportId, String packageCode, String proposeContractor) {
        safely("báo cáo thẩm định KQLCNT " + reportId, () -> {
            BiddingPackage pkg = biddingPackageRepository
                    .findByCompanyIdAndCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE).orElse(null);
            if (pkg == null) {
                log.warn("Ngân hàng giá: không tìm thấy gói {} (cid={})", packageCode, cid);
                return;
            }
            Map<String, Set<String>> partsByVendor = winnersOf(proposeContractor);
            if (partsByVendor.isEmpty()) {
                log.info("Ngân hàng giá: báo cáo thẩm định {} gói {} không có nhà thầu trúng", reportId, packageCode);
                return;
            }
            List<BiddingPackageItem> pkgItems = biddingPackageItemRepository
                    .findByCompanyIdAndBiddingPackageCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE);
            Lookups lk = lookups(cid);
            Map<String, PriceBank> existing = existingByVendorItem(cid, PriceBank.SOURCE_BIDDING_RESULT, pkg.getId());
            String sourceRef = "TDKQLCNT-" + reportId;

            partsByVendor.forEach((vendorCode, parts) -> {
                String vendorId = lk.vendorId(vendorCode);
                if (vendorId == null) {
                    log.warn("Ngân hàng giá: không tìm thấy NCC trúng {} trong danh mục (gói {})", vendorCode, packageCode);
                    return;
                }
                Set<Long> itemIds = new HashSet<>();
                for (BiddingPackageItem i : pkgItems) {
                    if (!inParts(parts, i)) continue;
                    ItemCatalogV2Service.Item item = lk.item(i.getMaterialCode());
                    if (item != null) itemIds.add(item.getId());
                }
                List<PriceBank> mine = existing.values().stream()
                        .filter(p -> vendorId.equals(p.getVendorId()) && itemIds.contains(p.getItemId()))
                        .toList();
                if (!mine.isEmpty()) {
                    mine.forEach(p -> {
                        p.setPriceSource(PriceBank.PRICE_SOURCE_BID_SELECTION);
                        p.setUpdateBy("system");
                    });
                    priceBankRepository.saveAll(mine);
                    log.info("Ngân hàng giá: thẩm định KQLCNT gói {} — NCC trúng {}: {} dòng thành giá chọn thầu",
                            packageCode, vendorCode, mine.size());
                    return;
                }
                // Chưa có giá thị trường của nhà thầu này ⇒ đọc HSDT (chuyển tenant, readBid tự trả lại)
                Map<String, BidLine> bid = readBid(cid, packageCode, vendorCode);
                pushBidding(cid, pkg, vendorCode, linesFromBid(pkg, pkgItems, parts, bid), sourceRef, true);
            });
        });
    }

    /** Nhà thầu trúng → các phần trúng ("*" = cả gói) từ JSON proposeContractor [{vendorCode, partCode, ...}]. */
    private static Map<String, Set<String>> winnersOf(String proposeContractor) {
        Map<String, Set<String>> out = new LinkedHashMap<>();
        if (isBlank(proposeContractor)) return out;
        try {
            JsonNode root = MAPPER.readTree(proposeContractor);
            for (JsonNode p : root.isArray() ? root : List.of(root)) {
                String vendorCode = p.path("vendorCode").asText(null);
                if (isBlank(vendorCode)) continue;
                String part = p.path("partCode").asText(null);
                out.computeIfAbsent(vendorCode, k -> new HashSet<>()).add(isBlank(part) ? "*" : part);
            }
        } catch (Exception e) {
            log.warn("Ngân hàng giá: không đọc được proposeContractor: {}", e.getMessage());
        }
        return out;
    }

    private static boolean inParts(Set<String> parts, BiddingPackageItem item) {
        return parts == null || parts.contains("*") || parts.contains(item.getPartCode());
    }

    /** Dòng giá theo hàng của gói (lọc theo phần; null = cả gói) có đơn giá trong HSDT. */
    private static List<Line> linesFromBid(BiddingPackage pkg, List<BiddingPackageItem> pkgItems, Set<String> parts,
                                           Map<String, BidLine> bidByPkgItemId) {
        List<Line> lines = new ArrayList<>();
        for (BiddingPackageItem item : pkgItems) {
            if (!inParts(parts, item)) continue;
            BidLine b = bidByPkgItemId.get(item.getId());
            if (b == null || (b.materialPrice() == null && b.constructionPrice() == null)) continue;
            lines.add(new Line(item.getMaterialCode(), decimal(b.materialPrice()), decimal(b.constructionPrice()),
                    isBlank(item.getCurrencyCode()) ? pkg.getCurrencyCode() : item.getCurrencyCode(),
                    decimal(b.materialTax()), decimal(b.constructionTax())));
        }
        return lines;
    }

    /** HSDT của nhà thầu: id dòng hàng gói → dòng chào giá. Luôn trả tenant như trước khi gọi. */
    private Map<String, BidLine> readBid(Long cid, String packageCode, String vendorCode) {
        String previousTenant = tenantManager.getCurrentTenant().get();
        Map<String, BidLine> out = new HashMap<>();
        try {
            BiddingEvaluationDto bid = biddingEvaluationService.getObject().getByPackageCodeAndVendorCode(cid, packageCode, vendorCode);
            if (bid != null && bid.getItems() != null) {
                for (BiddingEvaluationItemDto i : bid.getItems()) {
                    if (i.getBiddingPackageItemId() == null) continue;
                    out.put(i.getBiddingPackageItemId(), new BidLine(i.getBiddingPackageItemId(), i.getMaterialPrice(),
                            i.getMaterialTax(), i.getConstructionPrice(), i.getConstructionTax()));
                }
            }
        } catch (Exception e) {
            log.warn("Ngân hàng giá: không đọc được HSDT của {} gói {}: {}", vendorCode, packageCode, e.getMessage());
        } finally {
            restoreTenant(previousTenant);
        }
        return out;
    }

    /**
     * Công ty chủ đầu tư ứng với công ty cổng NCC: theo cấu hình SYSTEM_CONFIG (cặp source ↔ destination), xác nhận bằng
     * việc tìm thấy gói thầu. Khi trả về, tenant hiện tại đã là tenant của công ty tìm được.
     */
    private Long resolveBuyerCompany(Long portalCid, String packageCode) {
        Set<Long> candidates = new LinkedHashSet<>();
        try {
            Long c = systemConfigService.getSystemConfig(portalCid, "system");
            if (c != null && !c.equals(portalCid)) candidates.add(c);
        } catch (Exception e) {
            log.debug("getSystemConfig({}) lỗi: {}", portalCid, e.getMessage());
        }
        // Cấu hình lưu ở tenant cổng NCC (SystemConfigService cũng đọc ở đó)
        for (Object t : tenantManager.getTenantList()) {
            if (t.toString().equals(tenantVendor)) {
                tenantManager.getCurrentTenant().set(tenantVendor);
                break;
            }
        }
        for (SystemConfig sc : systemConfigRepository.findAllByType(com.xdp.utils.constant.Constants.SYSTEM_CONFIG_COMPANY)) {
            try {
                JsonNode content = MAPPER.readTree(sc.getContent());
                long source = content.path("source").asLong(0);
                long destination = content.path("destination").asLong(0);
                if (source == portalCid) {
                    if (sc.getCompanyId() != null && !sc.getCompanyId().equals(portalCid)) candidates.add(sc.getCompanyId());
                    if (destination != 0 && destination != portalCid) candidates.add(destination);
                } else if (destination == portalCid && source != 0) {
                    candidates.add(source);
                }
            } catch (Exception ignored) {
                // cấu hình không phải JSON cặp công ty
            }
        }
        // Phòng khi callback mang sẵn cid của chủ đầu tư
        candidates.add(portalCid);
        for (Long c : candidates) {
            try {
                tenantManager.setCurrentTenant(String.valueOf(c));
                if (biddingPackageRepository.findByCompanyIdAndCodeAndStatus(c, packageCode, Constants.ENTITY_ACTIVE).isPresent()) {
                    return c;
                }
            } catch (Exception e) {
                log.debug("Thử công ty {} cho gói {} lỗi: {}", c, packageCode, e.getMessage());
            }
        }
        return null;
    }

    private void restoreTenant(String previousTenant) {
        if (previousTenant == null) {
            tenantManager.getCurrentTenant().remove();
        } else {
            tenantManager.getCurrentTenant().set(previousTenant);
        }
    }

    /**
     * Ghi giá theo HSDT: một bản ghi cho mỗi gói + NCC + hàng; có rồi thì cập nhật giá.
     *
     * @param selected true = nhà thầu trúng ⇒ giá chọn thầu; false = giá thị trường (không hạ bản ghi đã là giá chọn thầu)
     */
    private void pushBidding(Long cid, BiddingPackage pkg, String vendorCode, List<Line> lines, String sourceRef,
                             boolean selected) {
        if (lines.isEmpty()) {
            log.info("Ngân hàng giá: HSDT của {} gói {} không có dòng nào có đơn giá", vendorCode, pkg.getCode());
            return;
        }
        Lookups lk = lookups(cid);
        String vendorId = lk.vendorId(vendorCode);
        if (vendorId == null) {
            log.warn("Ngân hàng giá: không tìm thấy NCC {} trong danh mục (gói {})", vendorCode, pkg.getCode());
            return;
        }
        Map<String, PriceBank> existing = existingByVendorItem(cid, PriceBank.SOURCE_BIDDING_RESULT, pkg.getId());
        List<PriceBank> toSave = new ArrayList<>();
        Instant now = Instant.now();
        for (Line l : lines) {
            ItemCatalogV2Service.Item item = lk.item(l.itemCode());
            if (item == null) continue;
            PriceBank pb = existing.get(vendorId + "|" + item.getId());
            if (pb == null) {
                pb = newRecord(cid, PriceBank.SOURCE_BIDDING_RESULT, PriceBank.PRICE_SOURCE_MARKET);
            }
            if (!selected && Objects.equals(pb.getPriceSource(), PriceBank.PRICE_SOURCE_BID_SELECTION)) continue;
            fill(pb, lk, vendorId, item, l, pkg.getId(), sourceRef, now);
            if (selected) pb.setPriceSource(PriceBank.PRICE_SOURCE_BID_SELECTION);
            toSave.add(pb);
        }
        priceBankRepository.saveAll(toSave);
        log.info("Ngân hàng giá: HSDT gói {} NCC {} ({}) — ghi {} dòng", pkg.getCode(), vendorCode,
                selected ? "giá chọn thầu" : "giá thị trường", toSave.size());
    }

    // ───────────────────────────── Báo giá (dùng chung) ─────────────────────────────

    /**
     * Ghi giá theo báo giá: một bản ghi cho mỗi gói + NCC + hàng của loại nguồn; có rồi thì cập nhật giá.
     *
     * @param selected true = NCC được chọn ⇒ chuyển nguồn giá thành giá chọn thầu; false = giữ nguồn giá hiện có
     *                 (tạo mới là giá thị trường)
     */
    private void pushQuotation(Long cid, String sourceType, String packageCode, String vendorCode, String quotationCode,
                               Instant effectiveDate, List<Line> lines, boolean selected) {
        if (lines.isEmpty() || isBlank(vendorCode)) return;
        BiddingPackage pkg = isBlank(packageCode) ? null : biddingPackageRepository
                .findByCompanyIdAndCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE).orElse(null);
        String packageId = pkg != null ? pkg.getId() : null;
        Lookups lk = lookups(cid);
        String vendorId = lk.vendorId(vendorCode);
        if (vendorId == null) {
            log.warn("Ngân hàng giá: không tìm thấy NCC {} trong danh mục (báo giá {})", vendorCode, quotationCode);
            return;
        }
        Map<String, PriceBank> existing = packageId == null ? Map.of() : existingByVendorItem(cid, sourceType, packageId);
        List<PriceBank> toSave = new ArrayList<>();
        for (Line l : lines) {
            if (l.materialPrice() == null) continue;
            ItemCatalogV2Service.Item item = lk.item(l.itemCode());
            if (item == null) {
                log.info("Ngân hàng giá: bỏ qua mã hàng {} (không có trong danh mục MD), báo giá {}", l.itemCode(), quotationCode);
                continue;
            }
            PriceBank pb = existing.get(vendorId + "|" + item.getId());
            if (pb == null) {
                pb = newRecord(cid, sourceType, PriceBank.PRICE_SOURCE_MARKET);
            }
            // Báo giá cũ hơn bản đã chọn ⇒ không ghi đè lại thành giá thị trường; chỉ cập nhật giá khi là NCC được chọn
            // hoặc bản ghi còn là giá thị trường.
            if (!selected && Objects.equals(pb.getPriceSource(), PriceBank.PRICE_SOURCE_BID_SELECTION)) continue;
            fill(pb, lk, vendorId, item, l, packageId, quotationCode,
                    effectiveDate != null ? effectiveDate : Instant.now());
            if (selected) pb.setPriceSource(PriceBank.PRICE_SOURCE_BID_SELECTION);
            toSave.add(pb);
        }
        priceBankRepository.saveAll(toSave);
        log.info("Ngân hàng giá: {} {} NCC {} ({}) — ghi {} dòng", sourceType, quotationCode, vendorCode,
                selected ? "giá chọn thầu" : "giá thị trường", toSave.size());
    }

    private Map<String, PriceBank> existingByVendorItem(Long cid, String sourceType, String packageId) {
        Map<String, PriceBank> out = new HashMap<>();
        for (PriceBank p : priceBankRepository.findAllByCompanyIdAndSourceTypeAndBiddingPackageIdAndStatus(
                cid, sourceType, packageId, Constants.ENTITY_ACTIVE)) {
            out.putIfAbsent(p.getVendorId() + "|" + p.getItemId(), p);
        }
        return out;
    }

    // ───────────────────────────── Giá nhập kho ─────────────────────────────

    /**
     * Phiếu nhập kho được duyệt bên scm-inv (sự kiện Kafka, xem InventoryReceiptApprovedHandler) ⇒ giá nhập kho (5).
     * Chỉ dòng có NCC. Mỗi (nguồn giá 5, NCC, hàng hoá, ĐVT) giữ MỘT bản ghi: chưa có thì tạo, có rồi thì cập nhật giá
     * — trừ khi phiếu cũ hơn mốc thời gian đang lưu (sự kiện đến muộn/đọc lại không ghi đè giá mới bằng giá cũ).
     *
     * <p>Payload: {code, documentDate, currency, vendorCode, lines: [{id, itemCode, unit, unitCost}]}; documentDate là
     * epoch millis hoặc ISO-8601.</p>
     *
     * @return {lines, created, updated, skipped}
     */
    public Map<String, Object> onInventoryReceiptApproved(Long cid, Map<String, Object> payload) {
        String code = str(payload.get("code"));
        String vendorCode = str(payload.get("vendorCode"));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("receipt", code);
        Object rawLines = payload.get("lines");
        List<?> lines = rawLines instanceof List<?> l ? l : List.of();
        result.put("lines", lines.size());
        if (isBlank(vendorCode)) {
            log.info("Ngân hàng giá: phiếu nhập kho {} không có NCC — bỏ qua", code);
            return skipAll(result, lines.size());
        }
        Lookups lk = lookups(cid);
        String vendorId = lk.vendorId(vendorCode);
        if (vendorId == null) {
            log.warn("Ngân hàng giá: phiếu nhập kho {} — không tìm thấy NCC {} trong danh mục", code, vendorCode);
            return skipAll(result, lines.size());
        }
        Instant date = instant(payload.get("documentDate"), Instant.now());
        String currencyCode = str(payload.get("currency"));

        // Bản ghi giá nhập kho hiện có của NCC: khoá hàng|ĐVT
        Map<String, PriceBank> existing = new HashMap<>();
        for (PriceBank p : priceBankRepository.findAllByCompanyIdAndPriceSourceAndVendorIdAndStatus(
                cid, PriceBank.PRICE_SOURCE_INVENTORY_RECEIPT, vendorId, Constants.ENTITY_ACTIVE)) {
            existing.merge(inventoryKey(p.getItemId(), p.getUnitId()), p, PriceBankSyncService::newer);
        }

        Map<String, PriceBank> toSave = new LinkedHashMap<>();
        int created = 0;
        int updated = 0;
        int skipped = 0;
        for (Object o : lines) {
            if (!(o instanceof Map<?, ?> line)) {
                skipped++;
                continue;
            }
            ItemCatalogV2Service.Item item = lk.item(str(line.get("itemCode")));
            BigDecimal unitCost = decimal(line.get("unitCost"));
            if (item == null || unitCost == null) {
                skipped++;
                continue;
            }
            // ĐVT của dòng nhập; không tra được thì theo ĐVT hàng hoá
            String unitId = lk.unitId(str(line.get("unit")));
            if (unitId == null) unitId = lk.unitId(item.getUnit());
            String key = inventoryKey(item.getId(), unitId);

            PriceBank pb = toSave.containsKey(key) ? toSave.get(key) : existing.get(key);
            boolean isNew = pb == null;
            if (!isNew && pb.getEffectiveDate() != null && date.isBefore(pb.getEffectiveDate())) {
                skipped++; // đã có giá từ phiếu mới hơn
                continue;
            }
            if (isNew) {
                pb = newRecord(cid, PriceBank.SOURCE_INVENTORY_RECEIPT, PriceBank.PRICE_SOURCE_INVENTORY_RECEIPT);
            }
            fill(pb, lk, vendorId, item, new Line(item.getCode(), unitCost, null, currencyCode), null,
                    code + "#" + str(line.get("id")), date);
            pb.setUnitId(unitId);
            pb.setNotes("Phiếu nhập kho " + code);
            if (!toSave.containsKey(key)) {
                if (isNew) created++;
                else updated++;
            }
            toSave.put(key, pb);
        }
        priceBankRepository.saveAll(toSave.values());
        log.info("Ngân hàng giá: phiếu nhập kho {} NCC {} — {} dòng, tạo {}, cập nhật {}, bỏ qua {}",
                code, vendorCode, lines.size(), created, updated, skipped);
        result.put("created", created);
        result.put("updated", updated);
        result.put("skipped", skipped);
        return result;
    }

    private static Map<String, Object> skipAll(Map<String, Object> result, int lines) {
        result.put("created", 0);
        result.put("updated", 0);
        result.put("skipped", lines);
        return result;
    }

    private static String inventoryKey(Long itemId, String unitId) {
        return itemId + "|" + (unitId == null ? "" : unitId);
    }

    /** Hai bản ghi trùng khoá (dữ liệu cũ): giữ bản có mốc thời gian mới hơn. */
    private static PriceBank newer(PriceBank a, PriceBank b) {
        Instant ta = a.getEffectiveDate() != null ? a.getEffectiveDate() : Instant.EPOCH;
        Instant tb = b.getEffectiveDate() != null ? b.getEffectiveDate() : Instant.EPOCH;
        return tb.isAfter(ta) ? b : a;
    }

    private static String str(Object o) {
        if (o == null) return null;
        String s = o.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private static BigDecimal decimal(Object o) {
        if (o == null) return null;
        if (o instanceof BigDecimal b) return b;
        try {
            return new BigDecimal(o.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Instant instant(Object o, Instant fallback) {
        if (o == null) return fallback;
        try {
            if (o instanceof Number n) return Instant.ofEpochMilli(n.longValue());
            String s = o.toString().trim();
            if (s.matches("-?\\d+(\\.\\d+)?")) return Instant.ofEpochMilli((long) Double.parseDouble(s));
            return Instant.parse(s);
        } catch (Exception e) {
            return fallback;
        }
    }

    // ───────────────────────────── Dùng chung ─────────────────────────────

    /** Dòng giá: mã hàng, đơn giá vật tư (hoặc đơn giá chung), đơn giá thi công/dịch vụ, mã tiền tệ, thuế suất. */
    private record Line(String itemCode, BigDecimal materialPrice, BigDecimal servicePrice, String currencyCode,
                        BigDecimal materialTaxRate, BigDecimal serviceTaxRate) {
        Line(String itemCode, BigDecimal materialPrice, BigDecimal servicePrice, String currencyCode) {
            this(itemCode, materialPrice, servicePrice, currencyCode, null, null);
        }
    }

    private PriceBank newRecord(Long cid, String sourceType, int priceSource) {
        PriceBank pb = new PriceBank();
        pb.setCompanyId(cid);
        pb.setStatus(Constants.ENTITY_ACTIVE);
        pb.setCreateBy("system");
        pb.setIsActive(true);
        pb.setSourceType(sourceType);
        pb.setPriceSource(priceSource);
        pb.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
        return pb;
    }

    private void fill(PriceBank pb, Lookups lk, String vendorId, ItemCatalogV2Service.Item item, Line l,
                      String packageId, String sourceRef, Instant effectiveDate) {
        pb.setVendorId(vendorId);
        pb.setItemId(item.getId());
        pb.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
        pb.setUnitId(lk.unitId(item.getUnit()));
        String currencyId = lk.currencyId(l.currencyCode());
        if (currencyId != null) pb.setCurrencyId(currencyId);
        pb.setMaterialPrice(l.materialPrice());
        pb.setMaterialTaxRate(l.materialTaxRate());
        pb.setServicePrice(l.servicePrice());
        pb.setServiceTaxRate(l.serviceTaxRate());
        BigDecimal unitPrice = l.materialPrice();
        if (l.servicePrice() != null) unitPrice = unitPrice == null ? l.servicePrice() : unitPrice.add(l.servicePrice());
        pb.setUnitPrice(unitPrice);
        if (packageId != null) pb.setBiddingPackageId(packageId);
        pb.setSourceRef(sourceRef);
        pb.setEffectiveDate(effectiveDate);
        pb.setUpdateBy("system");
    }

    /** Tra mã → id danh mục (NCC, hàng MD mới, ĐVT, tiền tệ), nạp một lần mỗi lượt đẩy. */
    private Lookups lookups(Long cid) {
        Map<String, String> vendors = new HashMap<>();
        for (VendorDto v : callMdService.getAllVendor(cid)) {
            if (v.getCode() != null && v.getId() != null) vendors.putIfAbsent(v.getCode(), v.getId());
        }
        Map<String, String> currencies = new HashMap<>();
        for (CurrencyDto c : callMdService.getAllCurrency(cid)) {
            if (c.getCode() != null && c.getId() != null) currencies.putIfAbsent(c.getCode(), c.getId());
        }
        return new Lookups(vendors, itemCatalogV2.itemsByCode(cid), currencies, unitNameResolver.forCompany(cid));
    }

    private record Lookups(Map<String, String> vendors, Map<String, ItemCatalogV2Service.Item> items,
                           Map<String, String> currencies, UnitNames units) {
        String vendorId(String code) {
            return isBlank(code) ? null : vendors.get(code);
        }

        ItemCatalogV2Service.Item item(String code) {
            return isBlank(code) ? null : items.get(code);
        }

        String currencyId(String code) {
            return isBlank(code) ? null : currencies.get(code);
        }

        String unitId(String unitCode) {
            return isBlank(unitCode) ? null : units.idOfCode(unitCode);
        }
    }

    private static BigDecimal decimal(Double v) {
        return v == null ? null : BigDecimal.valueOf(v);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    /**
     * Có transaction đang mở ⇒ chạy sau khi commit, trên luồng riêng (tránh tham gia transaction đã commit và phiên
     * Hibernate đã gắn tenant), mang theo tenant hiện tại; không có transaction ⇒ chạy luôn.
     */
    private void afterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            action.run();
            return;
        }
        String tenant = tenantManager.getCurrentTenant().get();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                CompletableFuture.runAsync(() -> {
                    if (tenant != null) tenantManager.getCurrentTenant().set(tenant);
                    try {
                        action.run();
                    } finally {
                        tenantManager.getCurrentTenant().remove();
                    }
                });
            }
        });
    }

    /** Lỗi đẩy giá không được làm hỏng việc phê duyệt chứng từ nguồn. */
    private void safely(String what, Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            log.error("Ngân hàng giá: đẩy giá từ {} lỗi: {}", what, e.getMessage(), e);
        }
    }
}
