package com.xdp.model;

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

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "quotation_item")
@SQLDelete(sql = "UPDATE {h-schema}quotation_item  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class QuotationItem extends ExPersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private Long itemId;                                //HHDV
    private Long itemDedailsId;                         //HHDV thong so ky thuat
    /** "V2" = itemId theo danh mục hàng MD mới (/v2/item); null = id danh mục ebidding-md cũ chưa chuyển (POST /item-catalog/migrate). */
    @Column(length = 10)
    private String itemCatalog;
    private String unitId;                              //don vi tinh
    private BigDecimal price;                           //don gia
    private String currencyId;                          //don vi tien te
    private BigDecimal taxPrice;                        //thue
    private String note;                                //ghi chu
    private String state;                               //trang thai
    private String quotationCode;                       //code cua me
    private String vendorCode;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")//Ma cua nha cung cap
    private Instant dateValidQuotation;                     //thoi gian hieu luc chao gia

    public static QuotationItemDto toDto(Long cid, String uid, QuotationItem entity) {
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
                .dateValidQuotation(entity.getDateValidQuotation())
                .companyId(cid)
                .createBy(entity.getCreateBy())
                .createDate(entity.getCreateDate())
                .updateBy(entity.getUpdateBy())
                .modifiedDate(entity.getModifiedDate())
                .status(entity.getStatus())
                .build();
    }
}
