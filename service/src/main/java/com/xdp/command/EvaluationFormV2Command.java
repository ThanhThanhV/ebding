package com.xdp.command;

import com.xdp.utils.enums.EvaluationCriteriaType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EvaluationFormV2Command {
    private String id;
    // Dùng để map thông tin với bảng EvaluationFormV2 bên MD
    private String refEvaluationFormIdMd;
    // Mã bộ tiêu chí đánh giá
    private String code;
    // Tên bộ tiêu chí đánh giá
    private String name;
    // Đánh giá nhà cung cấp (EvaluationVendorProcess) và Hồ sơ mua sắm (BiddingDocument) đều có bộ tiêu chí
    // ->> refId dùng để tham chiếu ứng với từng loại
    private Long refId;
    private Short type;
    private Boolean isEdit;
    private List<EvaluationTypeV2Command> evaluationTypes;
    private EvaluationCriteriaType evaluationCriteriaType;
}
