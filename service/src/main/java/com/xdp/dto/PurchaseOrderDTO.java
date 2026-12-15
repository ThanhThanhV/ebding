package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xdp.model.PurchaseOrderItem;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@SuperBuilder
@NoArgsConstructor
//@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseOrderDTO {
    private Long id;
    private String purchaseOrderCode;
    private String referenceId;
    private String referenceItemId;
    private String orderTypeId;
    private String statePurchaseOrder;
    private Instant orderDate;
    private String vendorId;
    private String vendorCode;
    private String term;
    private String paymentTerm;
    private String inChargeUserId;
    private String purchaseOrderName;
    @Column(columnDefinition = "varchar(5000)")
    private String description;
    private String state;
    private Integer status;
    private BigDecimal orderValue;
    private BigDecimal exchangeRate;
    private String objectType;
    private String warrantyPeriod;
    //progress
    private Long processInstanceId;
    private String poState;
    private List<PurchaseOrderItem> purchaseOrderItemList;

    private Instant expectTransactionDate;


    private Long budgetSpendingId;
    private String requestUnitCode;
    private String requester;
    private String fundCode;

    private String createBy;
    private String updateBy;

    /*
     * Thông tin đầu PO mua hàng ERP (scm-po) mà PO Mua sắm không có — FE gửi lên, ebidding KHÔNG bắt buộc khi lưu.
     * Lúc đồng bộ, PurchaseOrderErpMapper báo lỗi nếu thiếu trường scm-po bắt buộc (ghi "scm-po bắt buộc" bên dưới);
     * trường không bắt buộc để trống thì không gửi.
     */
    /** Loại PO mua hàng (header.type). scm-po bắt buộc. */
    private String type;
    /** Loại giao dịch (header.transType). */
    private String transType;
    /** Loại mua hàng (header.purchaseType). */
    private String purchaseType;
    /** Tổ chức mua hàng (header.purOrgId). scm-po bắt buộc. */
    private Long purOrgId;
    /** Nhóm mua hàng (header.purGroupId). scm-po bắt buộc. */
    private Long purGroupId;
    /** Trạng thái đơn hàng (header.orderStatus). */
    private String orderStatus;
    /** Loại dung sai nhận hàng: limited / unlimited (header.toleranceType). scm-po bắt buộc. */
    private String toleranceType;
    /** Tỷ lệ dung sai % (header.toleranceRate). */
    private BigDecimal toleranceRate;
    /** Đơn vị yêu cầu của dòng hàng (transaction.orgId). scm-po bắt buộc. */
    private Long orgId;

    /**
     * Nhãn của bản ghi/NCC đang gắn trên PO, server tự điền khi đọc chi tiết.
     * Danh sách gói mua sắm và danh mục NCC đều lọc theo phân quyền dữ liệu của người đọc,
     * nên người xử lý công việc (không phải người tạo PO) không tra được nhãn và màn hình hiện id trần.
     */
    private String referenceItemCode;
    private String referenceItemName;
    private String vendorName;

    /** Đồng bộ PO mua hàng ERP — chỉ đọc, server bỏ qua giá trị client gửi lên. */
    private String erpPoCode;
    private Long erpPoId;
    private String erpSyncState;
    private String erpSyncMessage;
    private Instant erpSyncedAt;


    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.purchase_order.getValue());
        workflowConfig.put("refType", Constants.Entity.purchase_order.getValue());
        workflowConfig.put("refId", getId());
    }
}

