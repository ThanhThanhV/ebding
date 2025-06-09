package com.xdp.dto;

import com.xdp.model.NegoPartItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class NegoPartDto {
    private Long id;
    private String partCode;
    private Long generalTotalAmount;
    private Long generalPreAmount;
    private Long packCost;
    private Long otherCost;
    private Boolean reOffer;
    private Boolean confirmed;
    private Integer totalSale;
    private String accept;
    private String executedContract;
    private String warrantyPeriod;
    private Long generalTaxAmount;
    private Long negotiationContractReportId;
    private List<NegoPartContentDto> reportContent;
    private List<NegoPartItemDto> totalPrice;
}
