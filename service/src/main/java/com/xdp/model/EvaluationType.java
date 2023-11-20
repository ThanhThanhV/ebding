package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.math.BigDecimal;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "evaluation_type")
@SQLDelete(sql = "UPDATE {h-schema}evaluation_type SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class EvaluationType extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String evaluationFormId;
    private boolean isForBidding;
    private Boolean isChange;
    private String evaluationMethod;
    private String score;
    private Integer minScore;
    private Integer percentageScoreTech;
    private Integer percentageScorePrice;
    private String evaluationId;
    @Column(columnDefinition = "nvarchar(1000)")
    private String evaluationName; //tên đánh giá
    private String evaluationCode; //loại đánh giá
    private String partCode;
    private Integer totalScore;
//    gia tri goi thau
    private BigDecimal totalBaseAmount;
//    doanh thu binh quan hang nam
    private BigDecimal averageAnnualRevenue;
//    gia tri hop dong tuong tu
    private BigDecimal sameContractAmount;
//    nguon luc tai chinh
    private BigDecimal financialResourceAmount;
//    so thu tu
    private Integer number;
// muc diem toi thieu
    private String minimumScore;
// muc diem toi da
    private String maximumScore;

        @Override
    public String getAuditPrimaryKey() {
        return (String) this.getId();
    }

    @Override
    public String getAuditParentRefKey() {
        return this.getEvaluationFormId();
    }
}
