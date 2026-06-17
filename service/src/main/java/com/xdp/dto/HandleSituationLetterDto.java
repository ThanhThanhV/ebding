package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Arrays;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class HandleSituationLetterDto {
    private String uuid;
    private Long id;
    private String biddingPackageCode;

    private String biddingPackageName;

    //    giá trị gói thầu
    private BigDecimal totalAmount;

    private String vendorSelectionMethod;

    //    hinh thuc lua chon nha thau
    private String biddingType;

    private Integer partNumber;

    //    nguồn vốn
    private String fundResource;

    //    gia du toan tung phan
    private String partialEstimateAmount;

    //    tieu de
    private String title;

    //    can cu phap ly
    private String legalBase;

    //    can cu bo sung
    private String additionalGrounds;

//    phuong thuc phat hanh ho so
    private String documentReleaseMethod;

    private String state;

    private Instant reOfferExpirationTime;

    private String reOfferPlan;

    private List<HandleSituationDetailDto> hsDetails;

    private String purchasePlanDetails;

    private String hslState;

    private Long processInstanceId;
    public List<DecideDto> getLegalBase() {
        try {
            if (this.legalBase == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.legalBase, DecideDto[].class));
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

    public List<BigDecimal> getPartialEstimateAmount(){
        try{
            if(this.partialEstimateAmount == null){
                return null;
            }
            String[] partEstimateAmounts = this.partialEstimateAmount.split(";");
            List<BigDecimal> result = Arrays.stream(partEstimateAmounts).map(BigDecimal::new).collect(Collectors.toList());
            return result;
        }catch (Exception ex){
            log.error(ex.getMessage());
            return null;
        }
    }

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.handle_situation_letter.getValue());
        workflowConfig.put("refType", Constants.Entity.handle_situation_letter.getValue());
        workflowConfig.put("refId", getId());
    }
}
