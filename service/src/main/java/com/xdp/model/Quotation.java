package com.xdp.model;

import com.xdp.dto.QuotationDto;
import com.xdp.dto.QuotationItemDto;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.Date;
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
@Where(clause="status <> 0")
public class Quotation extends ExPersistableEntity<Long>  {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private String quotationCode;           // Mã chào giá (1)
    private String vendorCode;              // Nhà cung cấp (2)
    private String title;                   // Tiêu đề chào giá (3)
    private Date validityPeriod;            // Hiệu lực chào giá (4)
    private String notes;                   // Ghi chú (5)0
    private Date dateValidQuotation;         //thoi gian hieu luc chao gia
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
