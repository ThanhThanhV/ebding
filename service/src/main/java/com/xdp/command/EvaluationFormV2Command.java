package com.xdp.command;

import com.xdp.utils.enums.EvaluationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationFormV2Command {
    private String id;
    // Dùng để map thông tin với bảng EvaluationFormV2 bên MD
    private String refIdMd;
    // Mã bộ tiêu chí đánh giá
    private String code;
    // Tên bộ tiêu chí đánh giá
    private String name;
    private Long biddingDocumentId;
    private Short type;
    private Boolean isEdit;
    private List<EvaluationTypeV2Command> evaluationTypes;
}
