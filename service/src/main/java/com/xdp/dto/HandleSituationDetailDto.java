package com.xdp.dto;

import com.xdp.model.HandleSituationVendor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class HandleSituationDetailDto {
    private String id;
    private String handleSituationLetterId;
    private String categoryCode;
    private String categoryName;
    private String partCode;
    private String evaluationResult;
    private String handleSituationMethod;
    private String report;
    private String propose;
    private Instant negotiationTime;
    private String negotiationContent;
    private String remark;
    private String fundResource;
    private List<HandleSituationVendor> vendors;

    public List<String> getNegotiationContent() {
        try {
            if (this.negotiationContent == null) {
                return null;
            }
            List<String> negotiationContent = Arrays.asList(this.negotiationContent.split(",").clone());
            return negotiationContent;
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

}
