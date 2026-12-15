package com.xdp.dto;

import java.math.BigDecimal;
import java.time.Instant;

public interface PurchaseRequisitionItemInterface {
    String getId();
    String getPurchaseRequisitionId();
    Long getCompanyId();
    String getPrNumber();
    String getMaterialCode();
    Long getShoppingSectorId();
    String getMaterialName();
    String getPartNumber();
    String getManufacturer();
    String getSpecifications();
    BigDecimal getQuantity();
    String getUnit();
    BigDecimal getValuationPrice();
    String getCurrencyCode();
    BigDecimal getTaxAmount();
    BigDecimal getTotalAmount();
    String getEquivalentManufacturer();
    String getPurpose();
    String getRemark();
    BigDecimal getPricePerUnit();
    BigDecimal getPreTaxAmount();
    Integer getPerUnit();
    String getItemNumber();
    String getDivisionRefNo();
    Integer getStatus();
    String getCreateBy();
    Instant getCreateDate();
    String getUpdateBy();
    Instant getModifiedDate();
    Long getVersion();
    Long getRefId();
    String getRequesterUid();
}
