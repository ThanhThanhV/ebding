package com.xdp.dto;

import com.xdp.dto.externalapi.ProjectDto;
import com.xdp.dto.externalapi.ZoneDto;
import com.xdp.model.ProcurementRequest;
import com.xdp.model.ProcurementRequestItem;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestDto {
    private Long id;

    //thông tin chung ycms:

    private Long procurementPlanId; // Kế hoạch mua sắm

    private Integer prType; // Loại yêu cầu mua sắm

    private String prCode; // Mã yêu cầu mua sắm

    private Instant startDate; // Ngày yêu cầu mua sắm

    private String prName; // Tên yêu cầu mua sắm

    private String receivingLocation; // dia diem nhan hang

    private String priorityId; // Mức độ khẩn cấp
    private String necessity; // Lý do cần cấp

    //Thong tin chi tiết ycms

    private String requester; // Người yêu cầu

    private String requestUnitId; // Đơn vị yêu cầu
    private String requestUnitCode; // Tên đơn vị yêu cầu

    private String budget; //ngan sach mua sam

    private String capitalSourceId; // Nguồn vốn

    private String signingVendorId; // Pháp nhân ký hợp đồng mua sắm

    private Instant receivingDate; //ngay giao/nhan

    //THong tin du an lien quan ycms

    private Long projectId; // Dự án liên quan
    private Long projectZone; // Dự án liên quan

    private String prState; // Trạng thái yêu cầu mua sắm

    private String usageState; // OPEN/CLOSED - đóng thì không cho chọn khi tạo gói mua sắm

    private String masterTimeline; // Kế hoạch tổng thể (Master timeline) // thêm mới

    //quy trinh

    private Long processInstanceId; // ID quy trình xử lý


    private String state; // Trạng thái xử lý
    private String projectPosition;

    //khac--------------------------------------------------------

    private String orderTypeId; // Loại đơn hàng

    private String description; // Mô tả chi tiết yêu cầu

    private String currencyCode; // Loại tiền tệ

    private Long fundId; // ID quỹ tài chính

    private Long initiatingUnitId; // Đơn vị phát sinh yêu cầu
    private String product;
    private String projectCategory;
    private String phase;

    private List<ProcurementRequestItemDto> listProcurementRequestItem;
    private ProcurementRequestTaskDto procurementRequestTaskDto;
    private ProjectDto project;
    private ZoneDto zone;

    private Instant expectTransactionDate; // Ngày giao dịch dự kiến

    //tisch hop FM
    private String fundCode;
    private Long budgetSpendingId;

    private String contractNumber;
    // Tích hợp PO-GR: Loại mua hàng / Hình thức mua của PR scm-po; trống thì lấy mặc định trong cấu hình
    private String defaultScmType;
    private String defaultScmPurchaseType;
    private String projectName;
    private String customerName;
    private String customerContract;
    private String contractDuration;
    private String implementationLocation;
    private String contractValue;
    private String otherContent;
    private Long versionId;
    private Long documentNumber;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.procurement_request.getValue());
        workflowConfig.put("refType", Constants.Entity.procurement_request.getValue());
        workflowConfig.put("refId", getId());
    }
}
