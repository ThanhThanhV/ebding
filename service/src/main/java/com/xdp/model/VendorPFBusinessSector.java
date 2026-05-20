package com.xdp.model;

import com.xdp.dto.VendorPFBusinessSectorDto;
import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "vendor_pf_business_sector")
@SQLDelete(sql = "UPDATE {h-schema}vendor_pf_business_sector  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class VendorPFBusinessSector extends ExPersistableEntity<Long>{
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private Long vendorPrequalificationFormId;

    private Long businessSectorId;
    public static VendorPFBusinessSector of(Long cid, String uid, VendorPFBusinessSectorDto dto){
        return VendorPFBusinessSector.builder()
                .businessSectorId(dto.getBusinessSectorId())
                .vendorPrequalificationFormId(dto.getVendorPrequalificationFormId())
                .companyId(cid)
                .createBy(uid)
                .build();
    }

    public static VendorPFBusinessSectorDto toDTO(Long cid, String uid, VendorPFBusinessSector dto){
        return VendorPFBusinessSectorDto.builder()
                .id((dto.getId()==null ? null : dto.getId()))
                .businessSectorId(dto.getBusinessSectorId())
                .vendorPrequalificationFormId(dto.getVendorPrequalificationFormId())
                .build();
    }
}
