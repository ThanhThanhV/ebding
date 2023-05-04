package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class POItemCommand implements Serializable {
    private String collectiveNumber;
    private String collectiveNumberItem;
    private String requistion;
    private String supplyCode;
    private String quantity;
    private String unit;
    private Date requestDate;
    private String price;
    private String currency;
    private String orderUnit;
    @JsonProperty("ZPLANT")
    private String ZPLANT;
    private String wareHouseInput;
    private String equipmentCode;
    private String tagCode;
    @JsonProperty("WOCode")
    private String WOCode;
    @JsonProperty("WODescription")
    private String WODescription;
    private String refPR;
    private String refPRLine;
    private String taxCode;
    @JsonProperty("ZDEL")
    private String ZDEL;
    private String conditionCode1;
    private String priceConditionCode1;
    private String conditionCode2;
    private String priceConditionCode2;
    private String conditionCode3;
    private String priceConditionCode3;
    private String conditionCode4;
    private String priceConditionCode4;
    private String conditionCode5;
    private String priceConditionCode5;
    private String conditionCode6;
    private String priceConditionCode6;
    private String conditionCode7;
    private String priceConditionCode7;
    private String conditionCode8;
    private String priceConditionCode8;
    private String conditionCode9;
    private String priceConditionCode9;
    private String conditionCode10;
    private String priceConditionCode10;
    private String conditionCode11;
    private String priceConditionCode11;
    private String conditionCode12;
    private String priceConditionCode12;
    private String conditionCode13;
    private String priceConditionCode13;
    private String conditionCode14;
    private String priceConditionCode14;
    private String itemCurrency;
    private String note1;
    private String note2;
    private String errorNote;
}
