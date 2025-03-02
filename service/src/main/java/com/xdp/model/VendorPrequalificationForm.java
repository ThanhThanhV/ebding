package com.xdp.model;

import com.xdp.dto.VendorPrequalificationFormDto;
import com.xdp.event.AuditTrailListener;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;


@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "vendor_prequalification_form")
@SQLDelete(sql = "UPDATE {h-schema}vendor_prequalification_form  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class VendorPrequalificationForm extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    // I. Thông tin chung của nhà cung cấp
    private String vendorName; // 1. Tên nhà cung cấp
    private String vendorCode; // 2. Tên viet tat
    private String website; // 3. Website
    private String parentCompany; // 4.cong ty me
    private String address; // 5. Địa chỉ văn phòng giao dịch
    private String phoneNumber; // 6. Số điện thoại liên hệ chính
    private Boolean isInternal; // 7. NCC noi bo ABC

    // II. Thông tin pháp lý của nhà cung cấp
    private String taxCode; // 1. Mã số thuế
    private String yearEstablished; // 2. Năm thành lập (Integer)
    private String addressBusinessLicense; // 3. dia chi tren ĐKKD (Integer)
    private String legalRepresentativeName; // 4. Tên người đại diện pháp luật
    private String legalRepresentativeTitle; // 5. Chức vụ
    private String legalRepresentativeEmail; // 6. Email người đại diện pháp luật
    private BigDecimal charterCapital; // 7. Vốn điều lệ (VND - Integer)

    // III. Thông tin lien he kinh doanh
    private String contactName; // 1. Đầu mối liên hệ chính
    private String contactEmail; // 1. Đầu mối liên hệ chính
    private String contactTitle; // 5. Chức vụ
    private String contactNumber; // 2. Đầu mối liên hệ chính

    // IV. Dữ liệu tài chính 3 năm gần nhất (Tách riêng bảng VendorFinancialData)
    private Boolean isProfit;
//    @OneToMany(mappedBy = "vendor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
//    private List<VendorFinancialData> financialDataList;

    // V. Thông tin ngân hàng
    private Long bankId;
    private String branch;
    private String bankAccountNumber;

    // VI. Đánh giá và hợp tác
    private Boolean isSignContract; //NCC mong muon ky hop dong voi chu

    // danh gia
    private String review;
    private Long vendorRatingId;

    // Trạng thái đăng ký
    private Integer state; // 1. Trạng thái đăng ký
    private Boolean isPass;
    public static VendorPrequalificationFormDto toDTO(Long cid, String uid, VendorPrequalificationForm entity) {
        return VendorPrequalificationFormDto.builder()
                .id(entity.getId())
                .vendorName(entity.getVendorName()) // Tên nhà cung cấp
                .vendorCode(entity.getVendorCode()) // Tên viết tắt
                .website(entity.getWebsite()) // Website
                .parentCompany(entity.getParentCompany()) // Công ty mẹ
                .address(entity.getAddress()) // Địa chỉ giao dịch
                .phoneNumber(entity.getPhoneNumber()) // Số điện thoại
                .isInternal(entity.getIsInternal()) // Nhà cung cấp nội bộ ABC

                // Thông tin pháp lý
                .taxCode(entity.getTaxCode()) // Mã số thuế
                .yearEstablished(entity.getYearEstablished()) // Năm thành lập
                .addressBusinessLicense(entity.getAddressBusinessLicense()) // Địa chỉ trên ĐKKD
                .legalRepresentativeName(entity.getLegalRepresentativeName()) // Tên người đại diện PL
                .legalRepresentativeTitle(entity.getLegalRepresentativeTitle()) // Chức vụ
                .legalRepresentativeEmail(entity.getLegalRepresentativeEmail()) // Email người đại diện PL
                .charterCapital(entity.getCharterCapital()) // Vốn điều lệ

                // Thông tin liên hệ kinh doanh
                .contactName(entity.getContactName()) // Đầu mối liên hệ chính
                .contactEmail(entity.getContactEmail()) // Email đầu mối liên hệ
                .contactTitle(entity.getContactTitle()) // Chức vụ đầu mối
                .contactNumber(entity.getContactNumber()) // SĐT đầu mối liên hệ

                // Dữ liệu tài chính
                .isProfit(entity.getIsProfit()) // Có báo cáo tài chính không?

                // Thông tin ngân hàng
                .bankId(entity.getBankId()) // Ngân hàng giao dịch chính
                .branch(entity.getBranch())
                .bankAccountNumber(entity.getBankAccountNumber())
                // Đánh giá hợp tác
                .isSignContract(entity.getIsSignContract()) // NCC có muốn ký hợp đồng không?
                .vendorRatingId(entity.getVendorRatingId())
                // Trạng thái đăng ký
                .state(entity.getState()) // Trạng thái đăng ký
                .isPass(entity.getIsPass())
                .review(entity.getReview())
                .createDate(entity.getCreateDate())
                .build();
    }


    public static VendorPrequalificationForm of(Long cid, String uid, VendorPrequalificationFormDto dto) {
        return VendorPrequalificationForm.builder()
                .vendorName(dto.getVendorName()) // Tên nhà cung cấp
                .vendorCode(dto.getVendorCode()) // Tên viết tắt
                .website(dto.getWebsite()) // Website
                .parentCompany(dto.getParentCompany()) // Công ty mẹ
                .address(dto.getAddress()) // Địa chỉ giao dịch
                .phoneNumber(dto.getPhoneNumber()) // Số điện thoại
                .isInternal(dto.getIsInternal()) // Nhà cung cấp nội bộ ABC

                // Thông tin pháp lý
                .taxCode(dto.getTaxCode()) // Mã số thuế
                .yearEstablished(dto.getYearEstablished()) // Năm thành lập
                .addressBusinessLicense(dto.getAddressBusinessLicense()) // Địa chỉ trên ĐKKD
                .legalRepresentativeName(dto.getLegalRepresentativeName()) // Tên người đại diện PL
                .legalRepresentativeTitle(dto.getLegalRepresentativeTitle()) // Chức vụ
                .legalRepresentativeEmail(dto.getLegalRepresentativeEmail()) // Email người đại diện PL
                .charterCapital(dto.getCharterCapital()) // Vốn điều lệ

                // Thông tin liên hệ kinh doanh
                .contactName(dto.getContactName()) // Đầu mối liên hệ chính
                .contactEmail(dto.getContactEmail()) // Email đầu mối liên hệ
                .contactTitle(dto.getContactTitle()) // Chức vụ đầu mối
                .contactNumber(dto.getContactNumber()) // SĐT đầu mối liên hệ

                // Dữ liệu tài chính
                .isProfit(dto.getIsProfit()) // Có báo cáo tài chính không?

                // Thông tin ngân hàng
                .bankId(dto.getBankId()) // Ngân hàng giao dịch chính
                .branch(dto.getBranch())
                .bankAccountNumber(dto.getBankAccountNumber())

                // Đánh giá hợp tác
                .isSignContract(dto.getIsSignContract()) // NCC có muốn ký hợp đồng không?
                .vendorRatingId(dto.getVendorRatingId())

                // Trạng thái đăng ký
                .state(dto.getState()) // Trạng thái đăng ký
                .isPass(dto.getIsPass())
                .review(dto.getReview())

                // Metadata
                .companyId(cid)
                .createBy(uid)
                .build();
    }



}
