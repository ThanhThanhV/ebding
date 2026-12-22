package com.xdp.service.erp;

import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.BiddingDocument;
import com.xdp.model.BiddingPackage;
import com.xdp.model.SupplierQuotation;
import com.xdp.model.SupplierQuotationItem;
import com.xdp.repository.BiddingDocumentRepository;
import com.xdp.repository.SupplierQuotationItemRepository;
import com.xdp.repository.SupplierQuotationRepository;
import com.xdp.repository.BiddingPackageItemRepository;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.lib.utils.Constants;
import com.xdp.utils.enums.BidPackageStateEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Nguồn dòng cho màn tạo PO (scm-po) khi chọn theo gói mua sắm thay vì chọn theo PR.
 *
 * <p>Gói -> các dòng PR scm-po của gói (dòng gói -> dòng YCMS -> scm_pr_line_id), rồi gọi nguyên
 * {@code POST /pr-header/search-by} của scm-po kèm {@code prLineIds}: kết quả cùng cấu trúc với khi chọn theo PR,
 * FE dựng và lưu PO như cũ, dòng PO vẫn tham chiếu dòng PR (ngân sách FM, chặn đặt vượt, truy vết giữ nguyên).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BiddingPackagePoSourceService {

    /** Gói đã đi hết luồng và được duyệt bước cuối mới được lập PO (cùng điều kiện màn PO cũ của ebidding). */
    static final Set<String> PO_STATES = Set.of(
            BidPackageStateEnum.PURCHASE_ORDER.getCode(),
            BidPackageStateEnum.PURCHASED.getCode());

    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final ScmPoPrClient scmPoPrClient;
    private final BiddingDocumentRepository biddingDocumentRepository;
    private final SupplierQuotationRepository supplierQuotationRepository;
    private final SupplierQuotationItemRepository supplierQuotationItemRepository;

    /**
     * @param search payload giống {@code search-by} của scm-po (purOrgId, purGroupId, remainingStock, ...);
     *               {@code prLineIds} do API tự đặt theo gói
     * @return nguyên {@code data} của scm-po {@code search-by}
     */
    public Object poSource(Long cid, String uid, String packageCode, Map<String, Object> search, int page, int size) {
        BiddingPackage bp = biddingPackageRepository
                .findByCompanyIdAndCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE)
                .orElseThrow(() -> new BusinessException("Không tìm thấy gói mua sắm " + packageCode));
        if (!PO_STATES.contains(bp.getState())) {
            throw new BusinessException("Gói mua sắm " + packageCode + " chưa tới bước Đặt hàng mua sắm, chưa lập PO được");
        }

        List<Long> lineIds = biddingPackageItemRepository.findScmPrLineIdsByPackage(cid, packageCode).stream()
                .filter(Objects::nonNull)
                .toList();
        if (lineIds.isEmpty()) {
            long items = biddingPackageItemRepository.countActiveByPackage(cid, packageCode);
            throw new BusinessException(items == 0
                    ? "Gói mua sắm " + packageCode + " không có dòng hàng nào"
                    : "Các dòng của gói " + packageCode + " chưa nối được sang PR mua hàng scm-po "
                    + "(yêu cầu mua sắm chưa đồng bộ hoặc đồng bộ lỗi)");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        if (search != null) {
            body.putAll(search);
        }
        body.put("prLineIds", lineIds);
        log.info("scm-pr: gói {} (tenant {}) -> {} dòng PR scm-po", packageCode, cid, lineIds.size());
        Object data = scmPoPrClient.prSearchBy(RequestContext.of(cid, uid), body, page, size);
        attachQuotationPrices(cid, packageCode, data);
        return data;
    }

    /**
     * Gói mua trực tiếp / nhỏ lẻ: gắn {@code quotationPrice} (đơn giá báo giá NCC đã duyệt) vào từng dòng PR của kết
     * quả, để FE đắp đơn giá dòng PO mà không phải gọi thêm {@code approved-by-package}. Gói không có báo giá (chào giá
     * cạnh tranh, đấu thầu) thì không gắn gì. Lỗi tra giá chỉ ghi log, không chặn danh sách dòng.
     */
    @SuppressWarnings("unchecked")
    private void attachQuotationPrices(Long cid, String packageCode, Object data) {
        if (!(data instanceof Map<?, ?> pageData) || !(pageData.get("content") instanceof List<?> headers)) {
            return;
        }
        try {
            Map<Long, Map<String, Object>> priceByLine = quotationPriceByScmLine(cid, packageCode);
            if (priceByLine.isEmpty()) {
                return;
            }
            for (Object h : headers) {
                if (!(h instanceof Map<?, ?> header) || !(header.get("prTransactionDTOs") instanceof List<?> lines)) {
                    continue;
                }
                for (Object l : lines) {
                    if (l instanceof Map<?, ?> line && line.get("id") != null) {
                        Map<String, Object> price = priceByLine.get(Long.valueOf(String.valueOf(line.get("id"))));
                        if (price != null) {
                            ((Map<String, Object>) line).put("quotationPrice", price);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("po-source gói {}: không gắn được đơn giá báo giá: {}", packageCode, e.getMessage());
        }
    }

    /** Id dòng PR scm-po -> đơn giá theo báo giá được chọn của gói. */
    private Map<Long, Map<String, Object>> quotationPriceByScmLine(Long cid, String packageCode) {
        Optional<SupplierQuotation> quotation = chosenQuotation(cid, packageCode);
        if (quotation.isEmpty()) {
            return Map.of();
        }
        SupplierQuotation q = quotation.get();
        ScmPrLineIndex index = ScmPrLineIndex.of(biddingPackageItemRepository.findScmPrLinesByPackage(cid, packageCode));
        Map<Long, Map<String, Object>> out = new HashMap<>();
        for (SupplierQuotationItem i : supplierQuotationItemRepository.findAllByQuotationCodeAndCompanyId(q.getQuotationCode(), cid)) {
            if (i.getStatus() != null && !Objects.equals(i.getStatus(), Constants.ENTITY_ACTIVE)) continue;
            if (i.getSalePrice() == null) continue;
            // Ưu tiên dòng gói mà dòng báo giá trỏ tới; không có thì theo mã YCMS + mã hàng (chỉ khi duy nhất)
            Long lineId = i.getBiddingItemId() != null ? index.byPackageItem(String.valueOf(i.getBiddingItemId())) : null;
            if (lineId == null) {
                lineId = index.byPrAndItem(i.getPrCode(), i.getItemCode());
            }
            if (lineId == null) continue;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("quotationId", q.getId());
            m.put("quotationCode", q.getQuotationCode());
            m.put("vendorCode", q.getVendorCode());
            m.put("quotationItemId", i.getId());
            m.put("itemCode", i.getItemCode());
            m.put("unit", i.getUnit());
            m.put("quantity", i.getQuantity());
            m.put("salePrice", i.getSalePrice());
            m.put("currencyCode", i.getCurrencyCode());
            out.put(lineId, m);
        }
        return out;
    }

    /**
     * Báo giá dùng làm đơn giá: báo giá được chỉ định ở hồ sơ chào giá chỉ định đã duyệt (mới nhất); chưa có thì chỉ
     * khi gói có đúng 1 NCC có báo giá đã duyệt (bản mới nhất). Nhiều NCC mà chưa chỉ định thì không đoán.
     */
    private Optional<SupplierQuotation> chosenQuotation(Long cid, String packageCode) {
        Optional<Long> selectedId = biddingDocumentRepository
                .findAllByCompanyIdAndBiddingCodeAndStateAndStatus(cid, packageCode, com.xdp.utils.constant.Constants.APPROVED, Constants.ENTITY_ACTIVE)
                .stream()
                .filter(d -> d.getSelectedQuotationId() != null)
                .max(Comparator.comparing(BiddingPackagePoSourceService::changedAt))
                .map(BiddingDocument::getSelectedQuotationId);
        if (selectedId.isPresent()) {
            return supplierQuotationRepository.findByIdAndCompanyId(selectedId.get(), cid);
        }
        Map<String, SupplierQuotation> latestByVendor = new LinkedHashMap<>();
        supplierQuotationRepository.findAllByCompanyIdAndBiddingPackageCodeAndStateAndStatus(
                        cid, packageCode, com.xdp.utils.constant.Constants.APPROVED, Constants.ENTITY_ACTIVE)
                .forEach(q -> latestByVendor.merge(String.valueOf(q.getVendorCode()), q, (a, b) ->
                        version(b) > version(a) ? b : a));
        return latestByVendor.size() == 1 ? latestByVendor.values().stream().findFirst() : Optional.empty();
    }

    private static Instant changedAt(BiddingDocument d) {
        return d.getModifiedDate() != null ? d.getModifiedDate() : (d.getCreateDate() != null ? d.getCreateDate() : Instant.EPOCH);
    }

    private static int version(SupplierQuotation q) {
        return q.getQuoteVersion() == null ? 0 : q.getQuoteVersion();
    }

    /**
     * Dòng của gói kèm id dòng PR scm-po — cho scm-po lập PO theo HỢP ĐỒNG (gọi nội bộ bằng key).
     * KHÔNG kiểm trạng thái gói: hợp đồng làm bên eContract không báo ngược về ebidding nên gói có thể không bao
     * giờ tới PURCHASE_ORDER; scm-po tự kiểm hợp đồng đã duyệt trước khi gọi.
     *
     * @return mỗi phần tử: packageItemId, prCode, itemCode, scmPrLineId (null nếu dòng chưa nối được)
     */
    public List<Map<String, Object>> scmPrLines(Long cid, String packageCode) {
        biddingPackageRepository
                .findByCompanyIdAndCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE)
                .orElseThrow(() -> new BusinessException("Không tìm thấy gói mua sắm " + packageCode));
        ScmPrLineIndex index = ScmPrLineIndex.of(biddingPackageItemRepository.findScmPrLinesByPackage(cid, packageCode));
        return index.lines().stream().map(l -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("packageItemId", l.packageItemId());
            m.put("prCode", l.prCode());
            m.put("itemCode", l.itemCode());
            m.put("scmPrLineId", l.scmPrLineId());
            return m;
        }).toList();
    }
}
