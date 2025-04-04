package com.xdp.dto;


import java.math.BigDecimal;
import java.util.Date;

public interface BpBdInterface {
    String getBiddingPackageId();

    String getBiddingPackageCode();

    String getBiddingPackageName();

    Date getClosedBiddingDate();

    Date getOpenedBiddingDate();

    String getBidCoverValue();

    String getBidCoverUnit();

    Long getEffectiveBiddingDocumentTime();

    String getEffectiveBiddingDocumentUnit();

    Long getBidEffectiveCoverTime();

    String getBidEffectiveCoverUnit();

    String getCurrencyCode();

    String getBuyerUnit();

    String getBiddingPackageState();

    String getTypeDocument();

    String getBiddingDocumentState();

    String getBiddingType();

    String getVendorSelectionMethod();

    String getBiddingPackageType();

    BigDecimal getTotalAmount();

    String getTotalAmountInWord();

    BigDecimal getEstimatedCost();

    String getEstimatedCostInWord();

    Integer getPackageNumber();

    BigDecimal getTaxAmount();

    String getPrNumbers();

    Integer getExecutionTerm();

    String getExecutionTimeUnit();

    Integer getWarrantyTerm();

    String getWarrantyTimeUnit();

    Integer getDeliverTerm();

    String getDeliverTimeUnit();

    String getFundResource();

    String getContractType();

    Date getCloseTime();

    Date getOpenTime();

    Date getNewCloseTime();

    Date getNewOpenTime();

    Integer getValidityBids();

    String getValidityBidsTimeUnit();

    Integer getModifiedValidityBids();

    String getModifiedValidityBidsTimeUnit();

    String getDivisionRefNos();

    String getReason();

    String getProcessTime();

    String getBiddingForm();

    String getDeliveryTerm();

    String getWarrantyPeriod();

    String getDurationOfContract();

    Date getCreateDate();
}
