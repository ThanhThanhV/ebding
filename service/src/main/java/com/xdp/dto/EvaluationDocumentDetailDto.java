package com.xdp.dto;

import com.xdp.model.EvaluationDocumentDetail;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationDocumentDetailDto implements Serializable {
    List<EvaluationDocumentDetail> details;
    private String comment;
    private Boolean splitPart;
    private Set<String> partCode;
    private String evaluationType;
    private String vendorCode;
    private String vendorName;
    private String employeeId;
    private String employeeName;
    private String belong;
}
