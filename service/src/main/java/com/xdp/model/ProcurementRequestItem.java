package com.xdp.model;

import com.xdp.dto.ProcurementRequestItemDto;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestItem extends PersistableEntity<Long> implements ShoppingSectorAware {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    @Column
    private String itemName; // Tên hàng hóa/dịch vụ
    @Column
    private String itemCode; // Mã hàng hóa/dịch vụ
    @Column
    private String explain; // dien giai HHDV
    @Column(columnDefinition = "text")
    private String itemSpec; // Thông số kỹ thuật
    @Column
    private String originatingUnit; // Đơn vị phát sinh yêu cầu mua sắm // thêm mới
    @Column
    private String capitalSourceCode; // Mã nguồn vốn// thêm mới
    @Column
    private String itemUnit; // Đơn vị tính
    @Column
    private BigDecimal itemQuantity; // Số lượng
    @Column
    private BigDecimal itemPrice; // Đơn giá dự kiến
    @Column
    private String bidScope; // Phạm vi gói thầu // thêm mới
    @Column
    private String productDesignCode; // Mã sản phẩm theo thiết kế (nếu có) // thêm mới
    @Column
    private String costAccountCode; // Mã Cost Account // thêm mới
    @Column
    private String costAllocationCode; // Mã cost phân bổ giá thành // thêm mới
    @Column
    private String costEstimationBasis; //Cơ sở lập dự toán

    @Column
    private String orgCode; //Phong ban

    @Column
    private Long orgId; //Phong ban

    @Column(name = "account_id")
    private String accountId; // Mã tài khoản

    @Column
    private Long procurementRequestId; // ID yêu cầu mua sắm

    @Column
    private Long budgetTransactionId; // ID giao dịch ngân sách

    @Column
    private String commitmentItemCode;

    @Column
    private String integrationKey;

    @Column
    private BigDecimal itemTotal; // Thành tiền

    @Column
    private BigDecimal tax; // Thuế

    @Column
    private Long refId; // id yêu cầu

    @Column
    private Integer purchasePurpose; // Mục đích mua: 1 - Mua mới, 2 - Dự phòng, 3 - Thay thế

    @Column
    private java.time.Instant requestDate; // Thời gian yêu cầu hàng về

    @Column
    private Long warehouseId; // Kho

    @Column
    private String warehouseCode;

    @Column
    private String warehouseName;

    @Column
    private Long siteId; // Nhà máy của kho

    @Column
    private String siteCode;

    @Column
    private String siteName;

    @Column
    private BigDecimal stockQuantity; // Tồn kho tại thời điểm lập yêu cầu

    /** Lĩnh vực mua sắm theo giá trị FE truyền khi lưu dòng (xem {@link ShoppingSectorAware}) — dùng lọc màn danh sách. */
    @Column
    private Long shoppingSectorId;

    /** Id dòng PR scm-po tương ứng, ghi sau khi đồng bộ YCMS sang scm-po (ProcurementRequestScmSyncService). */
    @Column
    private Long scmPrLineId;

    @Override
    public String shoppingSectorItemCode() {
        return itemCode;
    }

    public static ProcurementRequestItemDto toDTO(ProcurementRequestItem item){
        return ProcurementRequestItemDto.builder()
                .itemQuantity(item.getItemQuantity())
                .itemTotal(item.getItemTotal())
                .itemPrice(item.getItemPrice())
                .tax(item.getTax())
                .id(item.getId())
                .itemId(item.getId())
                .itemSpec(item.getItemSpec())
                .itemName(item.getItemName())
                .itemCode(item.getItemCode())
                .explain(item.getExplain())
                .itemUnit(item.getItemUnit())
                .budgetTransactionId(item.getBudgetTransactionId())
                .commitmentItemCode(item.getCommitmentItemCode())
                .integrationKey(item.getIntegrationKey())
                .purchasePurpose(item.getPurchasePurpose())
                .requestDate(item.getRequestDate())
                .warehouseId(item.getWarehouseId())
                .warehouseCode(item.getWarehouseCode())
                .warehouseName(item.getWarehouseName())
                .siteId(item.getSiteId())
                .siteCode(item.getSiteCode())
                .siteName(item.getSiteName())
                .stockQuantity(item.getStockQuantity())
                .shoppingSectorId(item.getShoppingSectorId())



                .build();
    }
}
