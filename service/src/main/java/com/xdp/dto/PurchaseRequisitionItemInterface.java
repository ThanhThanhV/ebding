package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;


public interface PurchaseRequisitionItemInterface {
    String getId();
    Long getCompanyId();
    String getPrNumber();
    String getMaterialCode();
    String getMaterialName();
    String getPartNumber();
    String getManufacturer();
    String getSpecifications();
    Integer getQuantity();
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
    Date getCreateDate();
    String getUpdateBy();
    Date getModifiedDate();
    Long getVersion();
}
