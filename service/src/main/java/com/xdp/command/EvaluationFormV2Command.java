package com.xdp.command;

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
    // Mã bộ tiêu chí đánh giá
    private String code;
    // Tên bộ tiêu chí đánh giá
    private String name;
    private List<EvaluationTypeV2Command> evaluationTypes;
}
