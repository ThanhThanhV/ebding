package com.xdp.model;

import com.xdp.dto.VendorFinancialDataDto;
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
@Table(name = "vendor_financial_data")
@SQLDelete(sql = "UPDATE {h-schema}vendor_financial_data  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class VendorFinancialData extends ExPersistableEntity<Long>{

    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    // Doanh thu
    private BigDecimal revenueLastTwoYear; // Doanh thu T-2
    private BigDecimal revenueLastYear; // Doanh thu T-1
    private BigDecimal revenueRecent;  // Doanh thu T

    private BigDecimal netProfitLastTwoYear; // Lợi nhuận sau thuế T-2
    private BigDecimal netProfitLastYear; // Lợi nhuận sau thuế T-1
    private BigDecimal netProfitRecent;  // Lợi nhuận sau thuế T

    private Long vendorPrequalificationFormId;

    public static VendorFinancialData of(Long cid, String uid, VendorFinancialDataDto dto) {
        return VendorFinancialData.builder()
                .revenueLastTwoYear(dto.getRevenueLastTwoYear())
                .revenueLastYear(dto.getRevenueLastYear())
                .revenueRecent(dto.getRevenueRecent())
                .netProfitLastTwoYear(dto.getNetProfitLastTwoYear())
                .netProfitLastYear(dto.getNetProfitLastYear())
                .netProfitRecent(dto.getNetProfitRecent())
                .vendorPrequalificationFormId(dto.getVendorPrequalificationFormId())
                .companyId(cid)
                .createBy(uid)
                .build();
    }

    // ✅ Hàm chuyển từ Entity sang DTO
    public static VendorFinancialDataDto toDTO(Long cid, String uid, VendorFinancialData entity) {
        return VendorFinancialDataDto.builder()
                .revenueLastTwoYear(entity.getRevenueLastTwoYear())
                .revenueLastYear(entity.getRevenueLastYear())
                .revenueRecent(entity.getRevenueRecent())
                .netProfitLastTwoYear(entity.getNetProfitLastTwoYear())
                .netProfitLastYear(entity.getNetProfitLastYear())
                .netProfitRecent(entity.getNetProfitRecent())
                .vendorPrequalificationFormId(entity.getVendorPrequalificationFormId())
//                .companyId(cid)
//                .createBy(uid)
                .build();
    }
}
