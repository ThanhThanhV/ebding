package com.xdp.command;

import com.xdp.dto.BiddingDocumentPartDto;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BidDocumentDto implements Serializable {
    private Long id;
    // Thông tin yêu cầu của gói thầu
    private String biddingDocumentName; // tên gói thầu
    private String code; // Mã số HSMT
    private String type; // Loại HSMT,HSYC
    private String biddingId;
    private String biddingType; // Hình thức LCNT
    private String biddingMethod; // Phương thức LCNT
    private String biddingCode;
    private Boolean conductSurvey; // Tổ chức khảo sát hiện trường (15)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant documentReleaseDate; // Thời điểm phát hành HSMT (2)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant bidClosingTime; // Thời điểm đóng thầu (19)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant bidOpeningTime; // Thời điểm mở thầu (20)
    private BigDecimal bidSecurityAmount; // Giá trị bảo lãnh dự thầu (17)
    private Integer bidSecurityValidity; // Thời hạn hiệu lực của bảo lãnh
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant createDate;
    private String createBy;
    private Long processInstanceId;
    private String state;

    // Thông tin yêu cầu của hợp đồng mua sắm
    private String contractType; // Hình thức hợp đồng (8)
    private Integer contractValidity; // Thời gian hiệu lực của hợp đồng
    private String contractValidityUnit; // đơn vị hiệu lực của hợp đồng
    private String deliveryLocation; // Địa điểm giao hàng
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant deliveryTime; // Thời gian giao hàng (20)
    private Integer warrantyTime; // Thời hạn bảo hành
    private String warrantyUnit; // Đơn vị bảo hành
    private String orgName;
    private String evaluationMethod; // Phương pháp đánh giá Hồ sơ dự thầu
    private Double technicalScore; // Tỷ trọng điểm kỹ thuật
    private String scale; // Thang điểm

    // Bộ tiêu chí đánh giá
    private EvaluationFormV2Command technicalEvaluationForm; // Bộ tiêu chí đánh giá kỹ thuật
    private EvaluationFormV2Command financialEvaluationForm;  // Bộ tiêu chí đánh giá tài chính
    // Tài liệu hồ sơ đính kèm HSMT (nếu có)
    private List<BiddingDocumentPartDto> biddingDocumentPartDto;

    // Phạm vi mua sắm
    //private String procurementScope;

    // Thông báo mời thầu trên cổng Portal
    private String noticeTemplate; // Mẫu thông báo mời thầu
    private String noticeTitle; // Tiêu đề gói thầu đăng tải
    private String noticeContent; // Nội dung

    private String fundCode; // Mã nguồn vốn
    private Integer effectivePeriod; // Thời gian hiệu lực của gói thầu
    private Boolean isAltTechMethod; // Có áp dụng phương pháp kỹ thuật thay thế không
    private Boolean hasSubSpecialVendor; // Có nhà thầu phụ đăc biệt không
    private String scopeOfWorkHasSubVendor; // Phạm vi công việc của nhà thầu phụ đặc biệt
    private Long vendorSelectionId;

    private Long appraisalBiddingDocumentId;
    // Tại liệu đính kèm
    private List<BiddingDocumentPartDto> documentPartDto;

    private String durationOfContract;

    private String evaluateTime;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant expectedReleaseTime; //thời gian dự kiến phát hành
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant expectedExpireTime; //thời gian dự kiến hết hạn nộp hồ sơ
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant expectedApproveTime; //thời gian dự kiến phê duyệt kết quả lựa chọn
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant expectedContractTime; //thời gian dự kiến ký kết hợp đồng
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant estimateStartTime;
    private Integer partNumber;
    private String selectedVendor; //Lựa chọn nha cung cap
    private String selectionReason; //Thong tin nha cung cap duoc lua chon

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.bidding_document.getValue());
        workflowConfig.put("refType", Constants.Entity.bidding_document.getValue());
        workflowConfig.put("refId", getId());
    }
}
