package com.xdp.dto;

import com.xdp.model.EvaluationDocumentDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class VendorEvaluationFinancePartDto {
    private String partCode;
    private String comment;
    private List<VendorEvaluationFinanceVendorDto> vendors;
}
