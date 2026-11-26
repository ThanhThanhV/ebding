package com.xdp.model;

import com.xdp.dto.SupplierPreQualificationFormDto;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.utils.constant.BiddingActivities;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import static com.xdp.utils.constant.BiddingActivities.fromCodeToValue;
import static com.xdp.utils.constant.BiddingActivities.fromValueToCode;

/**
 * Thông tin đăng kí sơ tuyển nhà cung cấp
 */
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SupplierPreQualificationForm extends PersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    Long id;
    Boolean evaluationStatus;
    String state;
    Long processInstanceId;

    /**
     * Thông tin chung
     */
    // Thông tin liên hệ
    @Enumerated(EnumType.STRING)
    BiddingActivities type; // Loại Hoạt động tham gia đấu thầu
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

    //Chứng chỉ
    @Column(columnDefinition = "TEXT")
    String certificates; // Json  danh sách chứng chỉ của doanh nghiệp

    //Giải thưởng
    @Column(columnDefinition = "TEXT")
    String awards; // Json  danh sách giải thưởng

    /**
     * Thông tin tài chính
     */

    Double charterCapital; //Vốn điều lệ
    String charterCurrency; //Đơn vị tiền tệ của Vốn điều lệ

    Double equityCapital;//Vốn chủ sở hữu
    String equityCurrency;//Đơn vị tiền tệ của Vốn chủ sở hữu

    @Column(columnDefinition = "TEXT")
    String financialStatement;//Báo cáo tài chính trong 3 năm gần nhất

    //------- Kinh nghiệm hoạt động
    @Column(columnDefinition = "TEXT")
    String operationalExperience;

    //---------  Json bảng Năng lực nhân sự
    @Column(columnDefinition = "TEXT")
    String employeeCompetency;

    //  Json bảng năng lực kĩ thuật
    @Column(columnDefinition = "TEXT")
    String technicalCompetency;

    // Json bảng mức độ an toàn
    @Column(columnDefinition = "TEXT")
    String safetyEvaluation;

    // Json bảng thông tin khác
    @Column(columnDefinition = "TEXT")
    String others;

    Boolean isAccept;//chấp nhận điều khoản

    /** "V2" = itemId trong các bảng JSON (operationalExperience...) theo danh mục hàng MD mới; null = id danh mục
     *  ebidding-md cũ chưa chuyển (POST /item-catalog/migrate). */
    @Column(length = 10)
    String itemCatalog;

    public static SupplierPreQualificationForm of(SupplierPreQualificationFormDto request) {
        return SupplierPreQualificationForm.builder()
                .id(request.getId())
                .evaluationStatus(request.getEvaluationStatus())
                .type(fromCodeToValue(request.getType()))
                .name(request.getName())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .webSite(request.getWebSite())
                .fax(request.getFax())
                .isBusinessRepresentative(request.isBusinessRepresentative())
                .internationalName(request.getInternationalName())
                .businessRegistration(request.getBusinessRegistration())
                .registrationAddress(request.getRegistrationAddress())
                .taxNumber(request.getTaxNumber())
                .establishmentYear(request.getEstablishmentYear())
                .isLegalRepresentative(request.isLegalRepresentative())
                .legalName(request.getLegalName())
                .legalRole(request.getLegalRole())
                .legalEmail(request.getLegalEmail())
                .legalPhone(request.getLegalPhone())
                .isBusinessRepresentative(request.isBusinessRepresentative())
                .businessName(request.getBusinessName())
                .businessRole(request.getBusinessRole())
                .businessEmail(request.getBusinessEmail())
                .businessPhone(request.getBusinessPhone())
                .isParentCompany(request.getIsParentCompany())
                .parentCompanyName(request.getParentCompanyName())
                .parentCompanyAddress(request.getParentCompanyAddress())
                .parentCompanyEmail(request.getParentCompanyEmail())
                .parentCompanyPhone(request.getParentCompanyPhone())
                .isAccept(request.getIsAccept())
                .build();
    }

    public static SupplierPreQualificationFormDto toDto(SupplierPreQualificationForm request) {
        return SupplierPreQualificationFormDto.builder()
                .id(request.getId())
                .processInstanceId(request.getProcessInstanceId())
                .state(request.getState())
                .evaluationStatus(request.getEvaluationStatus())
                .type(fromValueToCode(request.getType()))
                .name(request.getName())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .webSite(request.getWebSite())
                .fax(request.getFax())
                .isBusinessRepresentative(request.isBusinessRepresentative())
                .internationalName(request.getInternationalName())
                .businessRegistration(request.getBusinessRegistration())
                .registrationAddress(request.getRegistrationAddress())
                .taxNumber(request.getTaxNumber())
                .establishmentYear(request.getEstablishmentYear())
                .isLegalRepresentative(request.isLegalRepresentative())
                .legalName(request.getLegalName())
                .legalRole(request.getLegalRole())
                .legalEmail(request.getLegalEmail())
                .legalPhone(request.getLegalPhone())
                .isBusinessRepresentative(request.isBusinessRepresentative())
                .businessName(request.getBusinessName())
                .businessRole(request.getBusinessRole())
                .businessEmail(request.getBusinessEmail())
                .businessPhone(request.getBusinessPhone())
                .isParentCompany(request.getIsParentCompany())
                .parentCompanyName(request.getParentCompanyName())
                .parentCompanyAddress(request.getParentCompanyAddress())
                .parentCompanyEmail(request.getParentCompanyEmail())
                .parentCompanyPhone(request.getParentCompanyPhone())
                .isAccept(request.getIsAccept())
                .build();
    }

}
