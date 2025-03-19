package com.xdp.model;

import com.xdp.dto.PriceStandardDetailDto;
import com.xdp.lib.models.PersistableEntity;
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

import java.math.BigDecimal;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "price_standard_detail") //bảng giá tiêu chuẩn hàng hóa vật tư chi tiết
public class PriceStandardDetail extends PersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private Long priceStandardId; //
    private BigDecimal currentPrice; // "Đơn giá tại thời điểm tính"
    private BigDecimal priceDifference; // "Chênh lệch với đơn giá trước"
    private String convertUnitId; // đơn vị tính
    private Long itemId; // loại hàng hóa
    private Long itemGroupId; // nhóm hàng hóa

    // Convert DTO to Entity
    public static PriceStandardDetail of(Long companyId, String uid,PriceStandardDetailDto dto) {
        return PriceStandardDetail.builder()
                .id(dto.getId())
                .companyId(companyId)
                .createBy(uid)
                .createDate(dto.getCreateDate())
                .updateBy(dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate())
                .updateBy(uid)
                .priceStandardId(dto.getPriceStandardId())
                .currentPrice(dto.getCurrentPrice())
                .priceDifference(dto.getPriceDifference())
                .convertUnitId(dto.getConvertUnitId())
                .itemId(dto.getItemId())
                .itemGroupId(dto.getItemGroupId())
                .build();
    }

    // Convert Entity to DTO
    public static PriceStandardDetailDto toDTO(PriceStandardDetail entity) {
        return PriceStandardDetailDto.builder()
                .id(entity.getId())
                .companyId(entity.getCompanyId())
                .createBy(entity.getCreateBy())
                .createDate(entity.getCreateDate())
                .updateBy(entity.getUpdateBy())
                .modifiedDate(entity.getModifiedDate())
                .priceStandardId(entity.getPriceStandardId())
                .currentPrice(entity.getCurrentPrice())
                .priceDifference(entity.getPriceDifference())
                .convertUnitId(entity.getConvertUnitId())
                .itemId(entity.getItemId())
                .itemGroupId(entity.getItemGroupId())
                .build();
    }
}
