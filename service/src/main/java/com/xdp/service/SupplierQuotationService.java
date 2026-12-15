package com.xdp.service;

import com.xdp.dto.SupplierQuotationDto;
import com.xdp.dto.SupplierQuotationItemDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.Invoice;
import com.xdp.model.BiddingPackageItem;
import com.xdp.model.SupplierQuotation;
import com.xdp.model.SupplierQuotationItem;
import com.xdp.repository.SupplierQuotationItemRepository;
import com.xdp.repository.SupplierQuotationRepository;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.lib.utils.Constants.ENTITY_ACTIVE;

@Service
@RequiredArgsConstructor
public class SupplierQuotationService {

    private final SupplierQuotationRepository repository;
    private final SupplierQuotationItemRepository itemRepository;
    private final com.xdp.repository.BiddingPackageItemRepository biddingPackageItemRepository;
    private final WorkflowService workflowService;

    /** Lazy: tránh vòng phụ thuộc bean; chỉ dùng khi báo giá được duyệt. */
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private PriceBankSyncService priceBankSyncService;

    public Page<SupplierQuotation> filter(Long cid, String query, List<String> states, String vendorCode,
                                          List<String> createdBys, String fromDate, String toDate,
                                          List<Long> shoppingSectorIds, Pageable pageable) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        query = (query == null || query.isBlank()) ? null : query.trim();
        vendorCode = (vendorCode == null || vendorCode.isBlank()) ? null : vendorCode.trim();
        List<String> stateParam = (states == null || states.isEmpty()) ? null : states;
        List<String> createdByParam = (createdBys == null || createdBys.isEmpty()) ? null : createdBys;
        Instant from = fromDate != null ? LocalDate.parse(fromDate.substring(0, 10)).atStartOfDay(ZoneId.systemDefault()).toInstant() : null;
        Instant to = toDate != null ? LocalDate.parse(toDate.substring(0, 10)).atStartOfDay(ZoneId.systemDefault()).toInstant() : null;
        com.xdp.utils.ShoppingSectorFilter sector = com.xdp.utils.ShoppingSectorFilter.of(shoppingSectorIds);
        return repository.filter(cid, query, stateParam, vendorCode, createdByParam, from, to,
                sector.flag(), sector.ids(), pageable);
    }

    /**
     * Báo giá NCC ĐÃ PHÊ DUYỆT của 1 gói mua sắm — dùng cho Hồ sơ chào giá chỉ định (mua sắm trực tiếp).
     * Mỗi NCC chỉ lấy phiên bản mới nhất trong số các phiên bản đã duyệt; kèm danh sách hàng hoá.
     */
    public List<SupplierQuotationDto> findApprovedByPackage(Long cid, String biddingPackageCode) {
        Map<String, SupplierQuotation> latestByVendor = new java.util.LinkedHashMap<>();
        repository.findAllByCompanyIdAndBiddingPackageCodeAndStateAndStatus(cid, biddingPackageCode, "APPROVED", ENTITY_ACTIVE)
                .forEach(q -> latestByVendor.merge(q.getVendorCode(), q, (a, b) ->
                        (b.getQuoteVersion() == null ? 0 : b.getQuoteVersion()) > (a.getQuoteVersion() == null ? 0 : a.getQuoteVersion()) ? b : a));
        return latestByVendor.values().stream().map(q -> toDto(cid, q)).toList();
    }

    public SupplierQuotationDto findOne(Long cid, Long id) {
        SupplierQuotation entity = repository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy báo giá id: " + id));
        SupplierQuotationDto dto = toDto(cid, entity);
        dto.buildConfigWorkflow();
        return dto;
    }

    @Transactional
    public SupplierQuotationDto create(Long cid, String uid, SupplierQuotationDto dto) {
        if (repository.existsByQuotationCodeAndCompanyId(dto.getQuotationCode(), cid)) {
            throw new BusinessException("Mã báo giá đã tồn tại: " + dto.getQuotationCode());
        }

        // Auto-increment version
        int nextVersion = repository.findMaxVersion(cid, dto.getBiddingPackageCode(), dto.getVendorCode()) + 1;

        SupplierQuotation entity = MapperUtils.map(dto, SupplierQuotation.class);
        entity.setQuoteVersion(nextVersion);
        entity.setCompanyId(cid);
        entity.setCreateBy(uid);
        entity.setState("PENDING");
        entity = repository.save(entity);

        // Lưu items
        saveItems(cid, uid, entity.getQuotationCode(), entity.getBiddingPackageCode(), dto.getItems(), Map.of());
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                SupplierQuotation.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(entity).getMap());

        // Start workflow
        workflowService.startRequest(
                RequestContext.of(cid, uid),
                entity.getId(),
                entityName,
                entityName,
                entity.getQuotationCode(),
                variables
        );

        return toDto(cid, entity);
    }

    @Transactional
    public SupplierQuotationDto update(Long cid, String uid, Long id, SupplierQuotationDto dto) {
        SupplierQuotation entity = repository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy báo giá id: " + id));

        entity.setTitle(dto.getTitle());
        entity.setPaymentTermCode(dto.getPaymentTermCode());
        entity.setPaymentMethodCode(dto.getPaymentMethodCode());
        entity.setCommercialTermCode(dto.getCommercialTermCode());
        entity.setEffectiveDate(dto.getEffectiveDate());
        entity.setExpiredDate(dto.getExpiredDate());
        entity.setUpdateBy(uid);
        entity = repository.save(entity);

        // Xóa items cũ, lưu mới
        List<SupplierQuotationItem> oldItems = itemRepository.findAllByQuotationCodeAndCompanyId(entity.getQuotationCode(), cid);
        // Lĩnh vực mua sắm đã lưu theo mã hàng: dòng mới FE không truyền lại thì giữ
        Map<String, Long> savedSectors = new java.util.HashMap<>();
        oldItems.stream().filter(i -> i.getItemCode() != null && i.getShoppingSectorId() != null)
                .forEach(i -> savedSectors.putIfAbsent(i.getItemCode(), i.getShoppingSectorId()));
        oldItems.forEach(i -> i.setStatus(0));
        itemRepository.saveAll(oldItems);
        saveItems(cid, uid, entity.getQuotationCode(), entity.getBiddingPackageCode(), dto.getItems(), savedSectors);

        return toDto(cid, entity);
    }

    private void saveItems(Long cid, String uid, String quotationCode, String biddingPackageCode,
                           List<SupplierQuotationItemDto> itemDtos, Map<String, Long> savedSectors) {
        if (itemDtos == null || itemDtos.isEmpty()) return;
        List<SupplierQuotationItem> items = new ArrayList<>();
        for (SupplierQuotationItemDto itemDto : itemDtos) {
            SupplierQuotationItem item = MapperUtils.map(itemDto, SupplierQuotationItem.class);
            if (item.getShoppingSectorId() == null && item.getItemCode() != null) {
                item.setShoppingSectorId(savedSectors.get(item.getItemCode()));
            }
            item.setQuotationCode(quotationCode);
            item.setCompanyId(cid);
            item.setCreateBy(uid);
            items.add(item);
        }
        // Mã YCMS theo hàng gói — Tạo PO / hợp đồng lấy làm cột "Đơn hàng" mà không phải tự ghép lại hàng gói
        fillPrCodes(cid, biddingPackageCode, items, SupplierQuotationItem::getPrCode, SupplierQuotationItem::setPrCode,
                SupplierQuotationItem::getBiddingItemId, SupplierQuotationItem::getItemCode);
        itemRepository.saveAll(items);
    }

    /**
     * Điền mã YCMS (prCode) cho dòng báo giá chưa có, theo hàng của gói: ghép refId (biddingItemId của báo giá lưu refId
     * hàng gói) → id hàng gói → mã hàng (bỏ hoa thường/khoảng trắng). Mã YCMS = divisionRefNo, không có thì prNumber;
     * gói gộp nhiều YCMS lưu "PR1, PR2" → lấy mã đầu.
     */
    <T> void fillPrCodes(Long cid, String biddingPackageCode, List<T> rows,
                         java.util.function.Function<T, String> getPr, java.util.function.BiConsumer<T, String> setPr,
                         java.util.function.Function<T, Long> getBiddingItemId, java.util.function.Function<T, String> getItemCode) {
        if (biddingPackageCode == null || rows == null || rows.stream().allMatch(r -> getPr.apply(r) != null && !getPr.apply(r).isBlank())) {
            return;
        }
        List<BiddingPackageItem> pkgItems = biddingPackageItemRepository
                .findByCompanyIdAndBiddingPackageCodeAndStatus(cid, biddingPackageCode, ENTITY_ACTIVE);
        if (pkgItems.isEmpty()) return;
        for (T r : rows) {
            if (getPr.apply(r) != null && !getPr.apply(r).isBlank()) continue;
            Long bid = getBiddingItemId.apply(r);
            String code = getItemCode.apply(r) == null ? null : getItemCode.apply(r).trim().toUpperCase();
            BiddingPackageItem pi = pkgItems.stream().filter(x -> bid != null && bid.equals(x.getRefId())).findFirst()
                    .or(() -> pkgItems.stream().filter(x -> bid != null && String.valueOf(bid).equals(x.getId())).findFirst())
                    .or(() -> pkgItems.stream().filter(x -> code != null && x.getMaterialCode() != null
                            && code.equals(x.getMaterialCode().trim().toUpperCase())).findFirst())
                    .orElse(null);
            String pr = prCodeOf(pi);
            if (pr != null) setPr.accept(r, pr);
        }
    }

    static String prCodeOf(BiddingPackageItem pi) {
        if (pi == null) return null;
        String raw = pi.getDivisionRefNo() != null && !pi.getDivisionRefNo().isBlank() ? pi.getDivisionRefNo() : pi.getPrNumber();
        if (raw == null) return null;
        return java.util.Arrays.stream(raw.split(",")).map(String::trim).filter(s -> !s.isEmpty()).findFirst().orElse(null);
    }

    private SupplierQuotationDto toDto(Long cid, SupplierQuotation entity) {
        List<SupplierQuotationItem> items = itemRepository.findAllByQuotationCodeAndCompanyId(entity.getQuotationCode(), cid);
        List<SupplierQuotationItemDto> itemDtos = items.stream()
                .map(i -> MapperUtils.map(i, SupplierQuotationItemDto.class))
                .toList();
        // Báo giá lưu trước khi có prCode: điền khi đọc (không ghi DB)
        fillPrCodes(cid, entity.getBiddingPackageCode(), itemDtos, SupplierQuotationItemDto::getPrCode,
                SupplierQuotationItemDto::setPrCode, SupplierQuotationItemDto::getBiddingItemId, SupplierQuotationItemDto::getItemCode);
        SupplierQuotationDto dto = MapperUtils.map(entity, SupplierQuotationDto.class);
        dto.setItems(itemDtos);
        Integer maxVersion = repository.findMaxVersion(cid, entity.getBiddingPackageCode(), entity.getVendorCode());
        dto.setIsLatestVersion(entity.getQuoteVersion() != null && entity.getQuoteVersion().equals(maxVersion));
        return dto;
    }

    // ===== Workflow callbacks =====

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "APPROVED", req);
        // Báo giá NCC được duyệt ⇒ ngân hàng giá: giá thị trường (lỗi chỉ ghi log)
        priceBankSyncService.onSupplierQuotationApproved(cid, Long.parseLong(req.get("rootId").toString()));
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "REJECTED", req);
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "PENDING", req);
    }

    public void syncInit(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "INIT", req);
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "CANCELED", req);
    }

    @Transactional
    protected void syncStage(Long cid, String stage, Map<String, Object> req) {
        if (req.get("rootId") == null) {
            throw new BusinessException("processInstanceId không tồn tại");
        }
        Long processInstanceId = Long.parseLong(req.get("rootId").toString());
        SupplierQuotation entity = repository.findByCompanyIdAndStatusAndId(cid, ENTITY_ACTIVE, processInstanceId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy báo giá với processInstanceId: " + processInstanceId));
        entity.setState(stage);
        if ("CANCELED".equals(stage)) {
            entity.setProcessInstanceId(null);
        }
        repository.save(entity);
    }
}
