package com.xdp.model;

import com.xdp.dto.VendorPrequalificationFormDetailDto;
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

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "vendor_prequalification_form_detail")
@SQLDelete(sql = "UPDATE {h-schema}vendor_prequalification_form_detail  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class VendorPrequalificationFormDetail  extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private String criteria;
    private String supplierResponse;
    private String attachedFile;
    private Boolean isPassed;

    private Long vendorPrequalificationFormId;

    public static VendorPrequalificationFormDetail of(Long cid, String uid, VendorPrequalificationFormDetailDto dto){
        return VendorPrequalificationFormDetail.builder()
                .criteria(dto.getCriteria())
                .supplierResponse(dto.getSupplierResponse())
                .attachedFile(dto.getAttachedFile())
                .isPassed(dto.getIsPassed())
                .vendorPrequalificationFormId(dto.getVendorPrequalificationFormId())
                .companyId(cid)
                .createBy(uid)
                .build();
    }

    public static VendorPrequalificationFormDetailDto toDTO(Long cid, String uid, VendorPrequalificationFormDetail dto){
        return VendorPrequalificationFormDetailDto.builder()
                .id((dto.getId()==null ? null : dto.getId()))
                .criteria(dto.getCriteria())
                .supplierResponse(dto.getSupplierResponse())
                .attachedFile(dto.getAttachedFile())
                .isPassed(dto.getIsPassed())
                .vendorPrequalificationFormId(dto.getVendorPrequalificationFormId())
                .build();
    }

}
