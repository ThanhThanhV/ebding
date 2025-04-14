package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import com.xdp.utils.enums.EvaluationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "evaluation_form_v2")
/**
 * Bộ tiêu chí đánh giá
 * */
public class EvaluationFormV2 extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    // Dùng để map thông tin với bảng EvaluationFormV2 bên MD
    private String refIdMd;
    // Mã bộ tiêu chí đánh giá
    private String code;
    // Tên bộ tiêu chí đánh giá
    @Column(columnDefinition = "varchar(4000)")
    private String name;
    private Long biddingDocumentId;
    @Enumerated(EnumType.STRING)
    private EvaluationType type;

}