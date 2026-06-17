package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class SupplierPreQualificationFormDto {
     Long id;
     String state;
     Boolean evaluationStatus;
    Long processInstanceId;
    /**
     * 2.1 Thông tin chung
     */
    // Thông tin liên hệ
    String type; // Loại gói thầ
    String name; // tên nhà thầu
    String address;
    String phone;
    String email;
    String webSite;// Link website
    String fax;
    Boolean isInternationalMember;// Thuộc thành viên quốc tê
    String internationalName; // Tên tổ chức quốc tế trực thuộc

    //Thông tin pháp lí
    String businessRegistration; // giấy phép đăng kí kinh doanh
    String registrationAddress; //Địa chỉ trên giấy đăng ký kinh doanh
    String taxNumber; //Mã số thuế
    String establishmentYear;// Năm thành lập

    // Thông tin Đại diện pháp lý
    boolean isLegalRepresentative;
    String legalName; // Tên người đại diện pháp lí
    String legalRole; // Chức vụ người đại diện pháp lí
    String legalEmail; //  mail
    String legalPhone;

    //Thông tin Đại diện kinh doanh
    boolean isBusinessRepresentative;
    String businessName; // Tên người Đại diện kinh doanh
    String businessRole; // Chức vụ người Đại diện kinh doanh
    String businessEmail;
    String businessPhone;

    //Thông tin Công ty mẹ
    Boolean isParentCompany;
    String parentCompanyName;// Tên công ty mẹ
    String parentCompanyAddress;// Địa chỉ công ty mẹ
    String parentCompanyEmail;
    String parentCompanyPhone;

    // Chứng chỉ
    List<CertificateDto> certificates;

    // Giải thưởng
    List<AwardDto> awards;

    /**
     * 3.1 Thông tin tài chính
     */

    FinancialInformationDto financialInformation;

    /**
     * 4.1 Kinh nghiệm hoạt đông
     * */
    ExpConstruction expConstruction; // thi công, tư vấn thiết kế, tư vấn QS, tư vấn giám sát

    ExpForeign expForeign; // NT Nước ngoài

    ExpService expService; //  PRO HH-DV Phục vụ dự án và PRO ĐVVH

    ExpInsurance expInsurance; // NT bảo hiểm

    /**
     * 5.1 Năng lực nhân sự
     * */

    // Với type: thi công, tư vấn thiết kế, tư vấn QS, tư vấn GS, PRO HH-DV
    EmployeeCompetency1Dto employeeCompetency1;

    // Với type: PRO ĐVVH, Bảo hiểm
    EmployeeCompetency2Dto employeeCompetency2;

    /**
     * 6.1 năng lực kĩ thuật
     * */

    // Với type: thi công
    // danh sach danh sách máy móc
    List<EquipmentDto> equipments;

    // Với type: PRO ĐVVH
    // Danh sach phần mềm/giải pháp hỗ trợ quản lý
    List<SupportSoftwareDto> supports;

    List<SafetyEvaluationDto> safetyEvaluation; //mức độ an toàn

    /**
     * 7 Thông tin khác
     * */
    List<OtherInformationDto> others;

    Boolean isAccept; // chấp nhận điều khoản


    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.supplier_pre_qualification_form.getValue());
        workflowConfig.put("refType", Constants.Entity.supplier_pre_qualification_form.getValue());
        workflowConfig.put("refId", getId());
    }
}
