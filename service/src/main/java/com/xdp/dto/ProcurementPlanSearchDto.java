package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementPlanSearchDto {
    List<Integer> status;
    List<Long> departmentId;
    List<Long> fundingSourceId;
    List<String> ppState;
    Integer year;
    String planCode;
    String search;
}
