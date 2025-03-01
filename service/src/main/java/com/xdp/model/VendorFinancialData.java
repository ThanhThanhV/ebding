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
    private BigDecimal lastTwoYear; // Doanh thu T-2
    private BigDecimal lastYear; // Doanh thu T-1
    private BigDecimal recent;  // Doanh thu T

    private String type;

    private Long vendorPrequalificationFormId;

    public static VendorFinancialData of(Long cid, String uid, VendorFinancialDataDto dto){
        return VendorFinancialData.builder()
                .lastTwoYear(dto.getLastTwoYear())
                .lastYear(dto.getLastYear())
                .recent(dto.getRecent())
                .type(dto.getType())
                .vendorPrequalificationFormId(dto.getVendorPrequalificationFormId())
                .companyId(cid)
                .createBy(uid)
                .build();
    }

    public static VendorFinancialDataDto toDTO(Long cid, String uid, VendorFinancialData dto){
        return VendorFinancialDataDto.builder()
                .lastTwoYear(dto.getLastTwoYear())
                .lastYear(dto.getLastYear())
                .recent(dto.getRecent())
                .type(dto.getType())
                .vendorPrequalificationFormId(dto.getVendorPrequalificationFormId())
//                .companyId(cid)
//                .createBy(uid)
                .build();
    }
}
