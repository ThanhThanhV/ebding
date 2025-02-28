package com.xdp.dto;

import com.xdp.model.VendorPrequalificationFormDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VendorPrequalificationFormDto {
    private Long id;
    // Tên nhà cung cấp
    private String vendorName;
    // Mã số thuế
    private String taxCode;
    // Tên người đại diện pháp luật
    private String legalRepresentative;
    // Tên đầu mối liên hệ
    private String contactPerson;
    // Email
    private String email;
    // Doanh thu trung bình 3 năm gần nhất
    private BigDecimal averageRevenueLast3Years;
    // Nhà thầu đã từng có giao dịch với NVG
    private Boolean hasWorkedWithNVG;
    // Nhà thầu có hợp đồng không hoàn thành do lỗi của nhà thầu
    private Boolean hasUnfulfilledContracts;
    // Ngân hàng
    private String bankName;
    // Số tài khoản
    private Integer bankAccountNumber;
    // Chi nhánh ngân hàng
    private String branch;
    // Giấy phép Đăng ký kinh doanh của nhà thầu
    private String businessLicense;
    //ket qua lua chon nha thau
    private String vendorRating;
    //ket qua danh gia
    private Boolean isPass;
    //trang thai
    private Integer state;
    //file
    private MultipartFile multipartFile;
    //    // Ngành nghề kinh doanh
    private List<VendorPFBusinessSectorDto> vendorPFBusinessSectorDtos;
    //bo tieu chi danh gia
    private List<VendorPrequalificationFormDetailDto> vendorPrequalificationFormDetailDtos;

}
