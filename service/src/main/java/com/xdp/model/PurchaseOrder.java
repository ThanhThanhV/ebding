package com.xdp.model;

import com.xdp.dto.PurchaseOrderDTO;
import com.xdp.event.ChangeBidStateListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@EntityListeners(ChangeBidStateListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "purchase_order")
@SQLDelete(sql = "UPDATE {h-schema}purchase_order  SET status = 0 WHERE id=? AND version = ?")
//@SQLRestriction("status <> 0")
public class PurchaseOrder extends PersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private String purchaseOrderCode;
    private String referenceId;
    private String referenceItemId;
    private String prCode;
    private String orderTypeId;
    private String statePurchaseOrder;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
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
    private BigDecimal orderValue;
    private BigDecimal exchangeRate;
    private String objectType;
    private String warrantyPeriod;
    //progress
    private Long processInstanceId;
    private String poState;

    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expectTransactionDate;


    private Long budgetSpendingId;
    private String requestUnitCode;
    private String requester;
    private String fundCode;
    private String createBy;
    private String updateBy;

    /*
     * Thông tin mà scm-po bắt buộc nhưng Mua sắm không có — FE gửi lên, ebidding KHÔNG bắt buộc.
     * Để trống thì lúc đồng bộ lấy theo cấu hình nspace.erp-po.* (PurchaseOrderErpMapper).
     */
    /** Loại PO mua hàng ERP (header.type). Fallback: nspace.erp-po.type. */
    private String erpPoType;
    /** Tổ chức mua hàng (header.purOrgId). Fallback: nspace.erp-po.pur-org-id. */
    private Long erpPurOrgId;
    /** Nhóm mua hàng (header.purGroupId). Fallback: nspace.erp-po.pur-group-id. */
    private Long erpPurGroupId;
    /** Loại dung sai nhận hàng: limited / unlimited (header.toleranceType). Fallback: nspace.erp-po.tolerance-type. */
    private String erpToleranceType;
    /** Đơn vị yêu cầu của dòng hàng (transaction.orgId). Fallback: nspace.erp-po.org-id. */
    private Long erpOrgId;

    /*
     * Đồng bộ sang PO mua hàng ERP (scm-po). Chỉ PurchaseOrderErpSyncService ghi các trường này —
     * create/update của PO Mua sắm không nhận chúng từ client.
     */
    /** Mã PO mua hàng bên ERP do scm-po sinh. Có giá trị = đã đồng bộ thành công. */
    private String erpPoCode;
    /** Id PO mua hàng bên ERP. */
    private Long erpPoId;
    /** Trạng thái đồng bộ: xem {@link com.xdp.utils.enums.ErpSyncStateEnum}. Null = chưa đồng bộ lần nào. */
    private String erpSyncState;
    /** Lỗi lần đồng bộ gần nhất (rỗng khi thành công). */
    @Column(columnDefinition = "varchar(5000)")
    private String erpSyncMessage;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant erpSyncedAt;


    public PurchaseOrderDTO toDto(PurchaseOrder request, List<PurchaseOrderItem> purchaseOrderItemList) {
        return PurchaseOrderDTO.builder()
                .id(request.getId())
                .status(request.getStatus())  // Tên trường này hiện không có trong lớp PurchaseOrder, cần kiểm tra lại hoặc thêm vào lớp DTO nếu đúng
                .purchaseOrderCode(request.getPurchaseOrderCode())
                .referenceId(request.getReferenceId())
                .referenceItemId(request.getReferenceItemId())
                .orderTypeId(request.getOrderTypeId())
                .statePurchaseOrder(request.getStatePurchaseOrder())
                .orderDate(request.getOrderDate())  // Kiểm tra định dạng ngày tháng nếu cần
                .vendorId(request.getVendorId())
                .vendorCode(request.getVendorCode())
                .term(request.getTerm())
                .paymentTerm(request.getPaymentTerm())
                .inChargeUserId(request.getInChargeUserId())
                .purchaseOrderName(request.getPurchaseOrderName())
                .description(request.getDescription())
                .state(request.getState())
                .processInstanceId(request.getProcessInstanceId())
                .poState(request.getPoState())
                .purchaseOrderItemList(purchaseOrderItemList) // Danh sách các phần tử đơn hàng
                .orderValue(request.getOrderValue())
                .exchangeRate(request.getExchangeRate())
                .objectType(request.getObjectType())
                .warrantyPeriod(request.getWarrantyPeriod())
                .expectTransactionDate(request.getExpectTransactionDate())
                .budgetSpendingId(request.getBudgetSpendingId())
                .requester(request.getRequester())
                .requestUnitCode(request.getRequestUnitCode())
                .fundCode(request.getFundCode())
                .createBy(request.getCreateBy())
                .updateBy(request.getUpdateBy())
                .erpPoType(request.getErpPoType())
                .erpPurOrgId(request.getErpPurOrgId())
                .erpPurGroupId(request.getErpPurGroupId())
                .erpToleranceType(request.getErpToleranceType())
                .erpOrgId(request.getErpOrgId())
                .erpPoCode(request.getErpPoCode())
                .erpPoId(request.getErpPoId())
                .erpSyncState(request.getErpSyncState())
                .erpSyncMessage(request.getErpSyncMessage())
                .erpSyncedAt(request.getErpSyncedAt())
                .build();
    }

}
