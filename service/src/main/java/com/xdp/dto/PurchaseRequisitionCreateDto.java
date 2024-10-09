package com.xdp.dto;

import com.xdp.command.PRItemCreateCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PurchaseRequisitionCreateDto {
    private String purchaseRequisitionId;
    private String actor;
    private String currencyCode;
    private BigDecimal prTaxPercent;
    private String divisionRefNo;
    private String prNumber;
    private String biddingPackageId;
    private List<PRItemCreateCommand> items;
}
