package com.xdp.dto;

import com.xdp.model.VendorPrequalificationFormDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class VendorPrequalificationFormDto {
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
    private VendorFinancialDataDto vendorFinancialDataDto;
    // V. Thông tin ngân hàng
    private Long bankId;
    private String branch;
    private String bankAccountNumber;

    // VI. Đánh giá và hợp tác
    private Boolean isSignContract; //NCC mong muon ky hop dong voi chu
    private List<Long> vendorPFBusinessSectorId;

    // VII. Tai lieu dinh kem
//    private List<VendorPrequalificationFormDetailDto> vendorPrequalificationFormDetailDtos;

    // Tài liệu đính kèm
    private List<AttachmentFileDto> attachmentFileDtos;

    private List<VendorPrequalificationFormDetailDto> vendorPrequalificationFormDetailDtos;
    // Trạng thái đăng ký
    private Integer state; // 1. Trạng thái đăng ký
    private Boolean isPass;

    //danh gia
    private String review;

    private Long vendorRatingId;

    private Instant createDate;
    private EmailSendDto emailDto;

}
