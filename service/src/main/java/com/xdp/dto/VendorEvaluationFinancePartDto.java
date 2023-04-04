package com.xdp.dto;

import com.xdp.model.EvaluationDocumentDetail;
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
public class VendorEvaluationFinancePartDto {
    private String partCode;
    private String comment;
    private List<VendorEvaluationFinanceVendorDto> vendors;
}
