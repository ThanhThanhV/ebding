package com.xdp.model;

import com.xdp.command.EvaluationFormV2Command;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.utils.enums.EvaluationCriteriaType;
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
    private String refEvaluationFormIdMd;
    // Mã bộ tiêu chí đánh giá
    private String code;
    // Tên bộ tiêu chí đánh giá
    @Column(columnDefinition = "varchar(4000)")
    private String name;
    // Đánh giá nhà cung cấp (EvaluationVendorProcess) và Hồ sơ mua sắm (BiddingDocument) đều có bộ tiêu chí
    // ->> refId dùng để tham chiếu ứng với từng loại
    private Long refId;
    @Enumerated(EnumType.STRING)
    private EvaluationType type;
    @Enumerated(EnumType.STRING)
    private EvaluationCriteriaType evaluationCriteriaType;

    public static EvaluationFormV2Command toCmd (EvaluationFormV2 entity){
        return EvaluationFormV2Command.builder()
                .id(entity.getId())
                .refEvaluationFormIdMd(entity.getRefEvaluationFormIdMd())
                .code(entity.getCode())
                .name(entity.getName())
                .refId(entity.getRefId())
                .type(EvaluationType.fromValueToCode(entity.getType()))
                .build();
    }
}