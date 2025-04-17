package com.xdp.model;

import com.xdp.dto.BiddingEvaluationItemDto;
import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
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
import java.util.Date;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_evaluation_item")
@SQLDelete(sql = "UPDATE {h-schema}bidding_evaluation_item SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingEvaluationItem extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    //khoá ngoại của bảng BiddingEvaluation
    private Long biddingEvaluationId;
    //khoá ngoại của bảng BiddingPackageItem
    private String biddingPackageItemId;
    //thương hịệu
    private String branch;
    //model sản phẩm
    private String model;
    //xuất sứ
    private String origin;
    //đơn giá vật tư (%)
    private Double materialPrice;
    //thuế vật tư (%)
    private Double materialTax;
    //đơn giá thi công (%)
    private Double constructionPrice;
    //thuế thi công (%)
    private Double constructionTax;
    //ghi chú
    private String note;
    //don gia tieu chuan
    private Double standardPrice;

    public static BiddingEvaluationItem of(Long cid, String uid, Long id, BiddingEvaluationItemDto dto) {
        return BiddingEvaluationItem.builder()
                .id(dto.getId() == null ? null : dto.getId())
                .companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId())
                .createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy())
                .createDate(dto.getCreateDate() == null ? new Date() : dto.getCreateDate())
                .biddingEvaluationId(id)
                .biddingPackageItemId(dto.getBiddingPackageItemId())
                .branch(dto.getBranch())
                .model(dto.getModel())
                .origin(dto.getOrigin())
                .materialPrice(dto.getMaterialPrice())
                .materialTax(dto.getMaterialTax())
                .constructionPrice(dto.getConstructionPrice())
                .constructionTax(dto.getConstructionTax())
                .note(dto.getNote())
                .build();
    }

}
