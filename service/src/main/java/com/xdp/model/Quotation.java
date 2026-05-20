package com.xdp.model;

import com.xdp.dto.QuotationDto;
import com.xdp.dto.QuotationItemDto;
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

import java.time.Instant;
import java.util.List;

//su dung de cho nha cung cap chao gia tren portal
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "quotation")
@SQLDelete(sql = "UPDATE {h-schema}quotation  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class Quotation extends ExPersistableEntity<Long>  {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String quotationCode;           // Mã chào giá (1)
    private String vendorCode;              // Nhà cung cấp (2)
    private String title;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")// Tiêu đề chào giá (3)
    private Instant validityPeriod;            // Hiệu lực chào giá (4)
    private String notes;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")// Ghi chú (5)0
    private Instant dateValidQuotation;         //thoi gian hieu luc chao gia
    private String state;

    public static QuotationDto toDto(Long cid, String uid, Quotation entity, List<QuotationItemDto> quotationItemDtoList){
        return QuotationDto.builder()
                .id(entity.getId())
                .quotationCode(entity.getQuotationCode())
                .vendorCode(entity.getVendorCode())
                .title(entity.getTitle())
                .validityPeriod(entity.getValidityPeriod())
                .notes(entity.getNotes())
                .state(entity.getState())
                .dateValidQuotation(entity.getDateValidQuotation())
                .companyId(cid)
                .createBy(entity.getCreateBy())
                .createDate(entity.getCreateDate())
                .updateBy(entity.getUpdateBy())
                .modifiedDate(entity.getModifiedDate())
                .status(entity.getStatus())
                .quotationItemDtoList(quotationItemDtoList)
                .build();
    }

}
