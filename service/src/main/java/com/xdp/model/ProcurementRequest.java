package com.xdp.model;

import com.xdp.dto.ProcurementRequestDto;
import com.xdp.dto.ProcurementRequestItemDto;
import com.xdp.dto.ProcurementRequestTaskDto;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequest  extends PersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    //thông tin chung ycms:
    @Column
    private Long procurementPlanId; // Kế hoạch mua sắm
    @Column
    private Integer prType; // Loại yêu cầu mua sắm
    @Column
    private String prCode; // Mã yêu cầu mua sắm
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant startDate; // Ngày yêu cầu mua sắm
    @Column
    private String prName; // Tên yêu cầu mua sắm
    @Column
    private String receivingLocation; // dia diem nhan hang
    @Column
    private String priorityId; // Mức độ khẩn cấp
    @Column(columnDefinition = "varchar(1000)")
    private String necessity; // Lý do cần cấp

    //Thong tin chi tiết ycms
    @Column
    private String requester; // Người yêu cầu
    @Column
    private String requestUnitId; // Đơn vị yêu cầu
    @Column
    private String budget; //ngan sach mua sam
    @Column
    private String capitalSourceId; // Nguồn vốn
    @Column
    private String signingVendorId; // Pháp nhân ký hợp đồng mua sắm
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant receivingDate; //ngay giao/nhan

    //THong tin du an lien quan ycms
    @Column
    private Long projectId; // Dự án liên quan
    @Column
    private Long projectZone; // Dự án liên quan

    @Column
    private String prState; // Trạng thái yêu cầu mua sắm
    @Column
    private String masterTimeline; // Kế hoạch tổng thể (Master timeline) // thêm mới
    private String projectPosition;

    //quy trinh
    @Column
    private Long processInstanceId; // ID quy trình xử lý

    @Column
    private String state; // Trạng thái xử lý

    //khac--------------------------------------------------------
    @Column
    private String orderTypeId; // Loại đơn hàng

    @Column(length = 5000)
    private String description; // Mô tả chi tiết yêu cầu

    @Column
    private String currencyCode; // Loại tiền tệ

    @Column
    private Long fundId; // ID quỹ tài chính

    @Column
    private Long initiatingUnitId; // Đơn vị phát sinh yêu cầu
    @Column
    private String product; //San pham hinh thanh
    @Column
    private String projectCategory;  //Hang muc cong trình
    @Column
    private String phase; // phase

    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expectTransactionDate; // Ngày giao dịch dự kiến

    @Column
    private Long budgetSpendingId; // ID giao dịch tích hợp

    @Column
    private String fundCode; //ma ngan sach

    @Column
    private String requestUnitCode;

    @Column
    private String contractNumber; // Số hợp đồng

    @Column(length = 1000)
    private String projectName; // Tên dự án

    @Column
    private String customerName; // Tên khách hàng

    @Column(length = 1000)
    private String customerContract; // Hợp đồng với khách hàng

    @Column
    private String contractDuration; // Thời gian thực hiện hợp đồng

    @Column(length = 500)
    private String implementationLocation; // Địa điểm thực hiện

    @Column
    private String contractValue; // Giá trị hợp đồng

    @Column(length = 1000)
    private String otherContent; // Nội dung khác

    @Column
    private Long versionId;

    @Column
    private Long documentNumber;

    @Column
    private String usageState; // OPEN/CLOSED - đóng thì không cho chọn khi tạo gói mua sắm

    /*
     * Loại mua hàng (mã PurType) / Hình thức mua (centralized | decentralized) của PR scm-po khi đồng bộ.
     * Trống thì lấy giá trị mặc định trong PoGrIntegrationConfig.
     */
    @Column(name = "scm_type")
    private String defaultScmType;
    @Column(name = "scm_purchase_type")
    private String defaultScmPurchaseType;

    /*
     * Đồng bộ sang PR của scm-po khi công ty bật tích hợp PO-GR (PoGrIntegrationConfig.integratePoGr = 1).
     * Chỉ ProcurementRequestScmSyncService ghi các trường này (câu UPDATE riêng); không có trong DTO nên
     * create/update của YCMS không nhận chúng từ client.
     */
    /** Mã PR bên scm-po. */
    @Column
    private String scmPrCode;
    /** Id PR bên scm-po. */
    @Column
    private Long scmPrId;
    /** SYNCING / SYNCED / FAILED (ErpSyncStateEnum). Null = chưa đồng bộ lần nào. */
    @Column
    private String scmSyncState;
    /** Lỗi lần đồng bộ gần nhất (rỗng khi thành công). */
    @Column(columnDefinition = "varchar(5000)")
    private String scmSyncMessage;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant scmSyncedAt;

    // Thống kê PO của YCMS, nạp 1 lượt cho cả trang ở search() nên không sinh N+1
    @Transient
    private Long poCount;
    @Transient
    private BigDecimal poTotalQuantity;
    @Transient
    private BigDecimal poTotalAmount;


    public ProcurementRequestDto toDto(ProcurementRequest procurementRequest, List<ProcurementRequestItemDto> listProcurementRequestItem,
                                       ProcurementRequestTaskDto prt) {
        return ProcurementRequestDto.builder()
                .id(procurementRequest.getId())
                .product(procurementRequest.getProduct())
                .projectCategory(procurementRequest.getProjectCategory())
                .phase(procurementRequest.getPhase())
                .initiatingUnitId(procurementRequest.getInitiatingUnitId())
                .signingVendorId(procurementRequest.getSigningVendorId())
                .prCode(procurementRequest.getPrCode())
                .prName(procurementRequest.getPrName())
                .procurementPlanId(procurementRequest.getProcurementPlanId())
                .prState(procurementRequest.getPrState())
                .prType(procurementRequest.getPrType())
                .priorityId(procurementRequest.getPriorityId())
                .orderTypeId(procurementRequest.getOrderTypeId())
                .capitalSourceId(procurementRequest.getCapitalSourceId())
                .startDate(procurementRequest.getStartDate())
                .requestUnitId(procurementRequest.getRequestUnitId())
                .requester(procurementRequest.getRequester())
                .necessity(procurementRequest.getNecessity())
                .processInstanceId(procurementRequest.getProcessInstanceId())
                .state(procurementRequest.getState())
                .currencyCode(procurementRequest.getCurrencyCode())
                .listProcurementRequestItem(listProcurementRequestItem)
                .fundId(procurementRequest.getFundId())
                .description(procurementRequest.getDescription())
                .procurementRequestTaskDto(prt)
                .projectId(procurementRequest.getProjectId())
                .masterTimeline(procurementRequest.getMasterTimeline()) // thêm mới
                .receivingLocation(procurementRequest.getReceivingLocation()) // Thêm mới
                .receivingDate(procurementRequest.getReceivingDate()) // Thêm mới
                .budget(procurementRequest.getBudget()) // Thêm mới
                .projectZone(procurementRequest.getProjectZone())
                .projectPosition(procurementRequest.getProjectPosition())
                .budgetSpendingId(procurementRequest.getBudgetSpendingId())
                .fundCode(procurementRequest.getFundCode())
                .requestUnitCode(procurementRequest.getRequestUnitCode())
                .expectTransactionDate(procurementRequest.getExpectTransactionDate())
                .contractNumber(procurementRequest.getContractNumber())
                .projectName(procurementRequest.getProjectName())
                .customerName(procurementRequest.getCustomerName())
                .customerContract(procurementRequest.getCustomerContract())
                .contractDuration(procurementRequest.getContractDuration())
                .implementationLocation(procurementRequest.getImplementationLocation())
                .contractValue(procurementRequest.getContractValue())
                .otherContent(procurementRequest.getOtherContent())
                .projectId(procurementRequest.getVersionId())
                .documentNumber(procurementRequest.getDocumentNumber())
                .usageState(procurementRequest.getUsageState())
                .defaultScmType(procurementRequest.getDefaultScmType())
                .defaultScmPurchaseType(procurementRequest.getDefaultScmPurchaseType())
                .build();
    }
}
