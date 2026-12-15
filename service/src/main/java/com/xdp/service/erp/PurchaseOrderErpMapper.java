package com.xdp.service.erp;

import com.xdp.model.PurchaseOrder;
import com.xdp.model.PurchaseOrderItem;
import com.xdp.scm_po.sdk.dto.PoTransactionDTO;
import com.xdp.scm_po.sdk.dto.request.PoCreateRequest;
import com.xdp.scm_po.sdk.dto.request.PoItemRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Dịch PO Mua sắm (ebidding) sang yêu cầu tạo PO mua hàng ERP của scm-po-sdk.
 *
 * <p>Lớp thuần, không gọi service nào — mọi dữ liệu tra cứu (mã đơn vị tính, số hợp đồng, cấu hình)
 * do người gọi đưa vào, để kiểm thử được mà không cần dựng Spring.
 *
 * <p>Quy ước tiền của PO Mua sắm (theo màn hình ui-ebidding): {@code preTaxPrice} là thành tiền
 * TRƯỚC thuế của cả dòng, {@code tax} là thuế suất %, {@code totalAmount} là thành tiền SAU thuế.
 */
public final class PurchaseOrderErpMapper {

    /**
     * Trạng thái nghiệp vụ "Mới / Nháp" (draft) bên ERP — cột {@code status} của chứng từ SCM.
     *
     * <p>Dải số chung của SCM: 1 đã duyệt, 2 chờ duyệt, 3 từ chối, 4 huỷ, 5 mới (xem
     * {@code ApplicationConstants.CommonStatus} của scm-inv-sdk, {@code WorkflowStates.STATUS_*} của
     * so-service-v3). PO Mua sắm đã duyệt bên ebidding, nhưng sang ERP vẫn là bản nháp để bộ phận mua
     * hàng rà lại và tự gửi duyệt theo quy trình ERP.
     */
    static final int ERP_STATUS_DRAFT = 5;

    private static final int UNIT_COST_SCALE = 6;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private PurchaseOrderErpMapper() {
    }

    /**
     * @param unitCodeById mã đơn vị tính theo id danh mục (PO Mua sắm lưu id, ERP nhận mã)
     * @param contractNo   số hợp đồng của PO, có thể null
     * @param exchangeRate tỷ giá về tiền cơ sở (scm-po bắt buộc), người gọi tra sẵn nếu PO để trống
     * @throws IllegalArgumentException khi PO thiếu dữ liệu bắt buộc — thông điệp hiển thị được cho người dùng
     */
    public static PoCreateRequest toCreateRequest(PurchaseOrder po, List<PurchaseOrderItem> items,
                                                  Map<String, String> unitCodeById, String contractNo,
                                                  BigDecimal exchangeRate, ErpPoConfig config) {
        Objects.requireNonNull(po, "po");
        ErpPoConfig cfg = resolveConfig(po, config != null ? config : new ErpPoConfig());
        requireConfig(po, cfg);
        if (isBlank(po.getVendorCode())) {
            throw new IllegalArgumentException("PO " + po.getPurchaseOrderCode() + " chưa có nhà cung cấp");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("PO " + po.getPurchaseOrderCode() + " không có dòng hàng nào");
        }

        if (po.getOrderDate() == null) {
            throw new IllegalArgumentException("PO " + po.getPurchaseOrderCode() + " chưa có ngày đặt hàng");
        }
        if (exchangeRate == null) {
            throw new IllegalArgumentException("PO " + po.getPurchaseOrderCode() + " chưa có tỷ giá");
        }
        String currency = resolveCurrency(po, items);

        List<PoTransactionDTO> transactions = new ArrayList<>();
        BigDecimal baseAmount = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (PurchaseOrderItem item : items) {
            PoTransactionDTO tx = toTransaction(po, item, unitCodeById);
            tx.setOrgId(cfg.getOrgId());
            transactions.add(tx);
            baseAmount = baseAmount.add(tx.getTotalAmount());
            totalAmount = totalAmount.add(tx.getTotalAmountAfterTax());
        }

        ErpPoHeaderRequest header = new ErpPoHeaderRequest();
        header.setCode(po.getPurchaseOrderCode());
        header.setCompanyId(po.getCompanyId());
        header.setStatus(ERP_STATUS_DRAFT);
        header.setName(po.getPurchaseOrderName());
        header.setDescription(po.getDescription());
        header.setSupplier(po.getVendorCode().trim());
        header.setContractNo(contractNo);
        header.setCurrency(currency);
        header.setExchangeRate(exchangeRate);
        Instant orderDate = po.getOrderDate();
        Instant deliveryDate = po.getExpectTransactionDate() != null ? po.getExpectTransactionDate() : orderDate;
        header.setOrderDate(orderDate.toString());
        header.setOrderRequestDate(orderDate.toString());
        header.setDeliveryDate(deliveryDate.toString());
        header.setPaymentTerm(blankToNull(po.getPaymentTerm()));
        header.setRequester(po.getRequester());
        // responsibleId để trống: CRM không có người phụ trách (inChargeUserId đang lưu thời gian giao hàng dạng chữ,
        // createBy là người tạo), scm-po không bắt buộc. Quy ước: CRM không có và SCM không bắt buộc thì không gửi.
        header.setBaseAmount(baseAmount);
        header.setTotalAmount(totalAmount);
        header.setType(blankToNull(cfg.getType()));
        header.setTransType(blankToNull(cfg.getTransType()));
        header.setPurchaseType(blankToNull(cfg.getPurchaseType()));
        header.setPurOrgId(cfg.getPurOrgId());
        header.setPurGroupId(cfg.getPurGroupId());
        header.setOrderStatus(blankToNull(cfg.getOrderStatus()));
        header.setToleranceType(blankToNull(cfg.getToleranceType()));
        header.setToleranceRate(cfg.getToleranceRate());

        PoItemRequest itemRequest = new PoItemRequest();
        // Không bật showError: khi có lỗi dòng, createV2 của scm-po không lưu header mà vẫn đọc lại, nên lỗi thật
        // bị thay bằng "PoHeaderDTO Không tìm thấy dữ liệu". Tắt đi để scm-po ném thẳng lỗi dòng cho người dùng thấy.
        itemRequest.setShowError(false);
        itemRequest.setTransactions(transactions);

        return new PoCreateRequest(header, itemRequest);
    }

    /**
     * Loại tiền của PO, lấy từ dòng hàng. ERP giữ một loại tiền ở đầu PO; gộp nhiều loại là sai tiền mà không ai thấy.
     */
    public static String resolveCurrency(PurchaseOrder po, List<PurchaseOrderItem> items) {
        Set<String> currencies = new LinkedHashSet<>();
        for (PurchaseOrderItem item : items) {
            if (!isBlank(item.getCurrencyCode())) {
                currencies.add(item.getCurrencyCode().trim());
            }
        }
        if (currencies.isEmpty()) {
            throw new IllegalArgumentException("PO " + po.getPurchaseOrderCode() + " chưa có loại tiền");
        }
        if (currencies.size() > 1) {
            throw new IllegalArgumentException("PO " + po.getPurchaseOrderCode()
                    + " có nhiều loại tiền " + currencies + ", PO mua hàng ERP chỉ nhận một loại tiền");
        }
        return currencies.iterator().next();
    }

    /**
     * Các trường scm-po bắt buộc: ưu tiên giá trị FE nhập trên PO ({@code erp*}), PO để trống thì lấy cấu hình
     * {@code nspace.erp-po.*}. Không sửa {@code config} dùng chung của service.
     */
    static ErpPoConfig resolveConfig(PurchaseOrder po, ErpPoConfig config) {
        return ErpPoConfig.builder()
                .type(isBlank(po.getErpPoType()) ? config.getType() : po.getErpPoType())
                .transType(config.getTransType())
                .purchaseType(config.getPurchaseType())
                .purOrgId(nvl(po.getErpPurOrgId(), config.getPurOrgId()))
                .purGroupId(nvl(po.getErpPurGroupId(), config.getPurGroupId()))
                .orderStatus(config.getOrderStatus())
                .toleranceType(isBlank(po.getErpToleranceType()) ? config.getToleranceType() : po.getErpToleranceType())
                .toleranceRate(config.getToleranceRate())
                .orgId(nvl(po.getErpOrgId(), config.getOrgId()))
                .build();
    }

    /**
     * Báo rõ thiếu trường nào (tên trường trên PO và khoá cấu hình dự phòng), thay vì thông điệp "Loại là bắt buộc"
     * của scm-po khiến người dùng không biết phải nhập gì.
     */
    private static void requireConfig(PurchaseOrder po, ErpPoConfig cfg) {
        List<String> missing = new ArrayList<>();
        if (isBlank(cfg.getType())) {
            missing.add("Loại PO (erpPoType / nspace.erp-po.type)");
        }
        if (cfg.getPurOrgId() == null) {
            missing.add("Tổ chức mua hàng (erpPurOrgId / nspace.erp-po.pur-org-id)");
        }
        if (cfg.getPurGroupId() == null) {
            missing.add("Nhóm mua hàng (erpPurGroupId / nspace.erp-po.pur-group-id)");
        }
        // /po-header/validate không kiểm tra trường này, tới /po-header/create mới báo "Loại dung sai không được để trống".
        if (isBlank(cfg.getToleranceType())) {
            missing.add("Loại dung sai (erpToleranceType / nspace.erp-po.tolerance-type)");
        }
        // Tương tự: scm-po chỉ báo "Requested unit must not be blank" ở bước xử lý dòng hàng của /po-header/create.
        if (cfg.getOrgId() == null) {
            missing.add("Đơn vị yêu cầu (erpOrgId / nspace.erp-po.org-id)");
        }
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("PO " + po.getPurchaseOrderCode()
                    + " chưa có thông tin bắt buộc để đồng bộ PO mua hàng ERP: " + String.join(", ", missing));
        }
    }

    static PoTransactionDTO toTransaction(PurchaseOrder po, PurchaseOrderItem item, Map<String, String> unitCodeById) {
        String label = "PO " + po.getPurchaseOrderCode() + ", dòng " + nvl(item.getPurchaseOrderItemCode(), "?");
        if (isBlank(item.getPurchaseOrderItemCode())) {
            throw new IllegalArgumentException("PO " + po.getPurchaseOrderCode() + " có dòng chưa chọn HHDV");
        }
        if (item.getQuantity() == null || item.getQuantity() <= 0) {
            throw new IllegalArgumentException(label + ": số lượng phải lớn hơn 0");
        }
        if (item.getUnitPrice() == null || item.getUnitPrice().signum() < 0) {
            throw new IllegalArgumentException(label + ": chưa có đơn giá");
        }

        BigDecimal quantity = BigDecimal.valueOf(item.getQuantity());
        BigDecimal taxRate = item.getTax() != null ? item.getTax() : BigDecimal.ZERO;
        BigDecimal beforeTax = item.getPreTaxPrice() != null
                ? item.getPreTaxPrice()
                : item.getUnitPrice().multiply(quantity).subtract(nvl(item.getDiscountAmount(), BigDecimal.ZERO));
        BigDecimal afterTax = item.getTotalAmount() != null
                ? item.getTotalAmount()
                : beforeTax.add(beforeTax.multiply(taxRate).divide(HUNDRED, 2, RoundingMode.HALF_UP));

        PoTransactionDTO tx = new PoTransactionDTO();
        // checkId: scm-po trả lỗi từng dòng theo khoá này → map ngược về đúng dòng PO Mua sắm.
        tx.setCheckId(item.getId());
        tx.setItemCode(item.getPurchaseOrderItemCode().trim());
        tx.setUnit(unitCode(item, unitCodeById, label));
        tx.setQuantity(quantity);
        tx.setUnitCost(item.getUnitPrice());
        tx.setDiscountPercent(item.getDiscount());
        tx.setDiscount(item.getDiscountAmount());
        tx.setFinalUnitCost(beforeTax.divide(quantity, UNIT_COST_SCALE, RoundingMode.HALF_UP));
        tx.setTaxRate(taxRate);
        tx.setTaxAmount(afterTax.subtract(beforeTax));
        tx.setTotalAmount(beforeTax);
        tx.setTotalAmountAfterTax(afterTax);
        tx.setDescription(item.getDescription());
        return tx;
    }

    private static String unitCode(PurchaseOrderItem item, Map<String, String> unitCodeById, String label) {
        if (item.getUnitId() == null) {
            return null;
        }
        String code = unitCodeById == null ? null : unitCodeById.get(item.getUnitId());
        if (code == null) {
            throw new IllegalArgumentException(label + ": không tra được mã đơn vị tính " + item.getUnitId());
        }
        return code;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String blankToNull(String s) {
        return isBlank(s) ? null : s.trim();
    }

    private static <T> T nvl(T v, T fallback) {
        return v != null ? v : fallback;
    }
}
