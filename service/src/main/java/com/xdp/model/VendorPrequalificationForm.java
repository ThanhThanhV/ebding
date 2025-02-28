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
public class VendorPrequalificationForm  extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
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
//    // Ngành nghề kinh doanh
//    private String businessSectors;
    // Ngân hàng
    private String bankName;
    // Số tài khoản
    private Integer bankAccountNumber;
    // Chi nhánh ngân hàng
    private String branch;

    // danh gia ket qua va xep loai nha thau
    private String vendorRating;
    // ket qua danh gia
    private Boolean isPass;

    // Giấy phép Đăng ký kinh doanh của nhà thầu
    private String businessLicenseId;

    private Integer state;

    public static VendorPrequalificationFormDto toDTO(Long cid, String uid, VendorPrequalificationForm dto) {
        return VendorPrequalificationFormDto.builder()
                .id(dto.getId())
                .vendorName(dto.getVendorName())
                .taxCode(dto.getTaxCode())
                .legalRepresentative(dto.getLegalRepresentative())
                .contactPerson(dto.getContactPerson())
                .email(dto.getEmail())
                .averageRevenueLast3Years(dto.getAverageRevenueLast3Years())
                .hasWorkedWithNVG(dto.getHasWorkedWithNVG())
                .hasUnfulfilledContracts(dto.getHasUnfulfilledContracts())
                .bankName(dto.getBankName())
                .bankAccountNumber(dto.getBankAccountNumber())
                .branch(dto.getBranch())
                .vendorRating(dto.getVendorRating())
                .isPass(dto.getIsPass())
                .state(dto.getState())
                .build();
    }


    public static VendorPrequalificationForm of(Long cid, String uid, VendorPrequalificationFormDto dto ) {
        return VendorPrequalificationForm.builder()
//                .id(dto.getId())
                .vendorName(dto.getVendorName())
                .taxCode(dto.getTaxCode())
                .legalRepresentative(dto.getLegalRepresentative())
                .contactPerson(dto.getContactPerson())
                .email(dto.getEmail())
                .averageRevenueLast3Years(dto.getAverageRevenueLast3Years())
                .hasWorkedWithNVG(dto.getHasWorkedWithNVG())
                .hasUnfulfilledContracts(dto.getHasUnfulfilledContracts())
                .bankName(dto.getBankName())
                .bankAccountNumber(dto.getBankAccountNumber())
                .branch(dto.getBranch())
                .vendorRating(dto.getVendorRating())
                .isPass(dto.getIsPass())
                .state(dto.getState())
                .companyId(cid)
                .createBy(uid)
                .build();
    }

}
