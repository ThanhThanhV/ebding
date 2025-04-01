package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationVendorProcessDto {
    private Long id;
    private String name;
    private String code;
    private Long vendorEvaluationId;
    private String vendorId;
    private Long projectId;
    private String period;
    private Integer state;
    private String type;
    private Integer status;
    private Long reviewGroupId;
    private List<EvaluationVendorProcessDetailDto> evaluationVendorProcessDetailDtos;
}
