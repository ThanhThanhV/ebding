package com.xdp.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
@Getter@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class SupplierPreQualificationFormDto {
     Long id;
    /**
     * Thông tin chung
     */
    // Thông tin liên hệ
    Short type; // Loại gói thầu
    String name; // tên nhà thầu
    String address;
    String phone;
    String email;
    String webSite;// Link website
    String fax;
    Boolean isInternationalMember;// Thuộc thành viên quốc tê
    String internationalName; // Tên tổ chức quốc tế trực thuộc

    //Thông tin pháp lí
    Long businessRegistration; // giấy phép đăng kí kinh doanh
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

    List<CertificateDto> certificates;
    /**
     * Thông tin tài chính
     */

    Double charterCapital; //Vốn điều lệ
    String charterCurrency; //Đơn vị tiền tệ của Vốn điều lệ

    Double equityCapital;//Vốn chủ sở hữu
    String equityCurrency;//Đơn vị tiền tệ của Vốn chủ sở hữu

}
