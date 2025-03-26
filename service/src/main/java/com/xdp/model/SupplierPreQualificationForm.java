package com.xdp.model;

import com.xdp.utils.constant.BiddingActivities;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import java.util.List;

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
public class SupplierPreQualificationForm extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    Long id;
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
}
