package com.xdp.model;

import com.xdp.dto.QuotationItemDto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "quotation_item")
@SQLDelete(sql = "UPDATE {h-schema}quotation_item  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class QuotationItem extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private Long itemId;                                //HHDV
    private Long itemDedailsId;                         //HHDV thong so ky thuat
    private String unitId;                              //don vi tinh
    private String price;                               //don gia
    private String currencyId;                          //don vi tien te
    private String taxPrice;                            //thue
    private String note;                                //ghi chu
    private String state;                               //trang thai
    private String quotationCode;                       //code cua me
    private String vendorCode;                          //Ma cua nha cung cap
    public static QuotationItemDto toDto(Long cid, String uid, QuotationItem entity){
        return QuotationItemDto.builder()
                .id(entity.getId())
                .itemId(entity.getItemId())
                .itemDedailsId(entity.getItemDedailsId())
                .unitId(entity.getUnitId())
                .price(entity.getPrice())
                .currencyId(entity.getCurrencyId())
                .taxPrice(entity.getTaxPrice())
                .note(entity.getNote())
                .quotationCode(entity.getQuotationCode())
                .vendorCode(entity.getVendorCode())
                .build();
    }
}
