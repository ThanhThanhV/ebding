package com.xdp.service;

import com.xdp.model.BiddingPackage;
import com.xdp.model.CompetitiveEvaluation;
import com.xdp.model.CompetitiveEvaluationSelection;
import com.xdp.model.SupplierQuotation;
import com.xdp.model.SupplierQuotationItem;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.model.CompetitiveQuotation;
import com.xdp.model.CompetitiveQuotationItem;
import com.xdp.repository.CompetitiveEvaluationRepository;
import com.xdp.repository.CompetitiveQuotationItemRepository;
import com.xdp.repository.CompetitiveQuotationRepository;
import com.xdp.repository.CompetitiveEvaluationSelectionRepository;
import com.xdp.repository.SupplierQuotationItemRepository;
import com.xdp.repository.SupplierQuotationRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Dữ liệu prefill cho màn tạo hợp đồng bên ui-econtract. CHỈ đọc và trả DTO — không tạo hợp đồng.
 * Người dùng bấm Lưu ở màn tạo mới thì contract-service mới thực sự ghi.
 *
 * <p>Khoá trả về khớp tên field form HĐ để FE set thẳng. Riêng dòng hàng trả itemCode —
 * contract_item.itemId là id hàng hoá scm nên FE phải tra mã sang id qua danh mục của nó.
 * Bên A (pháp nhân ký) do FE tự điền từ master data — eBidding không có config MDM.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContractPrefillService {

    public static final String SOURCE_QUOTATION = "quotation";
    public static final String SOURCE_EVALUATION = "evaluation";

    private static final String TYPE_PURCHASE_CONTRACT = "purchase_contract";

    private final BiddingPackageRepository biddingPackageRepository;
    private final SupplierQuotationRepository supplierQuotationRepository;
    private final SupplierQuotationItemRepository supplierQuotationItemRepository;
    private final CompetitiveEvaluationRepository competitiveEvaluationRepository;
    private final CompetitiveEvaluationSelectionRepository selectionRepository;
    private final CompetitiveQuotationRepository competitiveQuotationRepository;
    private final CompetitiveQuotationItemRepository competitiveQuotationItemRepository;

    public Map<String, Object> build(Long cid, String source, String srcId, String vendorId) {
        if (SOURCE_EVALUATION.equalsIgnoreCase(source)) {
            return fromEvaluation(cid, srcId, vendorId);
        }
        // Báo giá đã gắn sẵn NCC nên không cần vendorId từ FE.
        return fromQuotation(cid, srcId);
    }

    /** Mua sắm trực tiếp: srcId = id báo giá NCC, dòng hàng lấy từ chính báo giá đó. */
    private Map<String, Object> fromQuotation(Long cid, String quotationId) {
        SupplierQuotation quotation = supplierQuotationRepository
                .findByIdAndCompanyId(Long.valueOf(quotationId), cid)
                .orElseThrow(() -> new IllegalArgumentException("Báo giá không tồn tại: " + quotationId));

        List<SupplierQuotationItem> quotationItems = supplierQuotationItemRepository
                .findAllByQuotationCodeAndCompanyId(quotation.getQuotationCode(), cid);

        List<Map<String, Object>> items = new ArrayList<>();
        for (SupplierQuotationItem q : quotationItems) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("itemCode", q.getItemCode());
            it.put("itemName", q.getItemName());
            it.put("orderUnit", q.getUnit());
            it.put("quantity", q.getQuantity());
            it.put("price", q.getSalePrice());
            it.put("totalValue", multiply(q.getQuantity(), q.getSalePrice()));
            it.put("note", q.getNote());
            items.add(it);
        }

        BiddingPackage pkg = biddingPackageRepository
                .findByCompanyIdAndCodeAndStatus(cid, quotation.getBiddingPackageCode(), Constants.ENTITY_ACTIVE)
                .orElse(null);

        Map<String, Object> out = pkg != null ? baseHeader(pkg) : new LinkedHashMap<>();
        out.putIfAbsent("type", TYPE_PURCHASE_CONTRACT);
        out.put("biddingPackageCode", quotation.getBiddingPackageCode());
        out.put("commodityServices", items);
        out.put("relatedInvolves", vendorParty(cid, quotation.getVendorCode()));
        return out;
    }

    /** Chào giá cạnh tranh: srcId = id đánh giá, dòng hàng lấy từ kết quả lựa chọn NCC. */
    private Map<String, Object> fromEvaluation(Long cid, String evaluationId, String vendorId) {
        Long id = Long.valueOf(evaluationId);
        CompetitiveEvaluation evaluation = competitiveEvaluationRepository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new IllegalArgumentException("Đánh giá hồ sơ chào giá không tồn tại: " + evaluationId));

        BiddingPackage pkg = biddingPackageRepository
                .findByCompanyIdAndCodeAndStatus(cid, evaluation.getBiddingPackageCode(), Constants.ENTITY_ACTIVE)
                .orElse(null);

        List<CompetitiveEvaluationSelection> selections =
                selectionRepository.findAllByEvaluationIdAndCompanyId(id, cid).stream()
                        .filter(s -> vendorId != null && vendorId.equals(s.getSelectedVendorCode()))
                        .collect(Collectors.toList());

        Map<String, String> unitByItemCode = unitsOfVendorQuotation(cid, evaluation.getBiddingPackageCode(), vendorId);

        List<Map<String, Object>> items = new ArrayList<>();
        for (CompetitiveEvaluationSelection s : selections) {
            // BA: có mã hàng thay thế thì lấy mã thay thế.
            boolean hasReplace = s.getItemCodeReplace() != null && !s.getItemCodeReplace().isBlank();
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("itemCode", hasReplace ? s.getItemCodeReplace() : s.getItemCode());
            it.put("itemName", hasReplace ? s.getItemNameReplace() : s.getItemName());
            it.put("orderUnit", unitByItemCode.get(hasReplace ? s.getItemCodeReplace() : s.getItemCode()));
            it.put("quantity", s.getQuantity());
            it.put("price", s.getUnitPrice());
            it.put("totalValue", s.getTotalPrice());
            it.put("specifications", s.getDescription());
            it.put("note", null); // BA: luồng chào giá cạnh tranh để trống ghi chú
            items.add(it);
        }

        Map<String, Object> out = pkg != null ? baseHeader(pkg) : new LinkedHashMap<>();
        out.putIfAbsent("type", TYPE_PURCHASE_CONTRACT);
        out.put("biddingPackageCode", evaluation.getBiddingPackageCode());
        out.putIfAbsent("biddingPackageName", evaluation.getBiddingPackageName());
        out.put("commodityServices", items);
        out.put("relatedInvolves", vendorParty(cid, vendorId));
        return out;
    }

    /**
     * Bảng kết quả lựa chọn NCC không lưu ĐVT, phải lấy vòng qua báo giá cạnh tranh của chính NCC đó
     * trong cùng gói. Nhiều phiên bản báo giá thì lấy phiên bản mới nhất.
     */
    private Map<String, String> unitsOfVendorQuotation(Long cid, String biddingPackageCode, String vendorCode) {
        Map<String, String> unitByItemCode = new HashMap<>();
        if (biddingPackageCode == null || vendorCode == null) return unitByItemCode;

        CompetitiveQuotation quotation = competitiveQuotationRepository
                .findAllByCompanyIdAndBiddingPackageCodeAndStatusNot(cid, biddingPackageCode, 0).stream()
                .filter(q -> vendorCode.equals(q.getVendorCode()))
                .max(Comparator.comparing(q -> q.getQuoteVersion() == null ? 0 : q.getQuoteVersion()))
                .orElse(null);
        if (quotation == null) return unitByItemCode;

        for (CompetitiveQuotationItem qi : competitiveQuotationItemRepository
                .findAllByQuotationCodeAndCompanyId(quotation.getQuotationCode(), cid)) {
            // Báo giá có thể chào mã thay thế — map cả 2 mã về cùng ĐVT.
            if (qi.getItemCode() != null) unitByItemCode.putIfAbsent(qi.getItemCode(), qi.getUnit());
            if (qi.getItemCodeReplace() != null) unitByItemCode.putIfAbsent(qi.getItemCodeReplace(), qi.getUnit());
        }
        return unitByItemCode;
    }

    private Map<String, Object> baseHeader(BiddingPackage pkg) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("type", TYPE_PURCHASE_CONTRACT);
        out.put("biddingPackageCode", pkg.getCode());
        out.put("biddingPackageName", pkg.getName());
        // Hình thức LCNT là biddingType (DIRECT_PURCHASE, COMPETITIVE_OFFER, ...).
        // vendorSelectionMethod là thứ khác: một giai đoạn mấy túi hồ sơ (VSM_ONE_PHASE_*).
        out.put("selectionMethod", pkg.getBiddingType());
        // BA: đơn vị tiền tệ lấy mặc định của hợp đồng, KHÔNG lấy theo gói mua sắm.
        return out;
    }

    /**
     * Bên B = Nhà cung cấp. contract_related.refId là id vendor MDM kiểu số, eBidding lưu mã dạng
     * chữ (AMOS, SAVIS) nên phải tra qua ebidding_md vendor.new_id. Trả kèm vendorCode để FE hiển thị
     * khi NCC chưa đồng bộ MDM. Bên A (pháp nhân ký) do FE điền từ master data.
     */
    private Map<String, Object> vendorParty(Long cid, String vendorCode) {
        Map<String, Object> vendor = new HashMap<>();
        vendor.put("refType", "vendor");
        vendor.put("vendorCode", vendorCode);
        // NCC chưa đồng bộ sang MDM thì refId null — FE để trống bên B cho người dùng tự chọn.
        vendor.put("refId", vendorCode == null ? null
                : supplierQuotationRepository.findMdmVendorIdByCode(cid, vendorCode));

        Map<String, Object> parties = new LinkedHashMap<>();
        parties.put("B", vendor);
        return parties;
    }

    private static BigDecimal multiply(BigDecimal a, BigDecimal b) {
        return a == null || b == null ? null : a.multiply(b);
    }

}
