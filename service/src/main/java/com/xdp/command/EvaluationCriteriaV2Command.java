package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationCriteriaV2Command {
    private String id;
    //    ma tieu chi, ma phuong phap
    private String code;
    //    ten tieu chi, ten phuong phap
    private String name;
    // Diễn giải
    private String description;
    // Chi tiết yêu cầu
    private String requestDetail;
    // Trọng số
    private Integer percent;
}
