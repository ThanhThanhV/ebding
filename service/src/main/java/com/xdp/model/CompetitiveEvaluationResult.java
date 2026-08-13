package com.xdp.model;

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

// Kết quả đánh giá tổng hợp: mỗi row = 1 hạng mục + 1 NCC
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "competitive_evaluation_result")
@SQLDelete(sql = "UPDATE {h-schema}competitive_evaluation_result SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class CompetitiveEvaluationResult extends ExPersistableEntity<Long> {

    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private Long evaluationId;
    private Integer step;
    private String category;
    private String vendorCode;
    private String value;
}
