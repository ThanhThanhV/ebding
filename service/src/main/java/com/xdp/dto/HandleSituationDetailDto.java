package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.command.ReOfferPlanCommand;
import com.xdp.model.HandleSituationVendor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class HandleSituationDetailDto {
    private String id;
    private String handleSituationLetterId;
    private String categoryCode;
    private String partCode;
    private String evaluationResult;
    private String handleSituationMethod;
    private String report;
    private String propose;
    private Date negotiationTime;
    private String negotiationContent;
    private String remark;
    private Date reOfferExpirationTime;
    private String reOfferPlan;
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

    public List<ReOfferPlanDto> getReOfferPlan() {
        try {
            if (this.reOfferPlan == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.reOfferPlan, ReOfferPlanDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
