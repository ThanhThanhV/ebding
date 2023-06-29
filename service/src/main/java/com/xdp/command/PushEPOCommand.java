package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xdp.dto.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PushEPOCommand implements Serializable {
    @JsonProperty("TransactionId")
    private String TransactionId;
    @JsonProperty("Code")
    private String Code;
    @JsonProperty("Number")
    private String Number;
    @JsonProperty("PoNumber")
    private String PoNumber;
    @JsonProperty("Name")
    private String Name;
    @JsonProperty("Type")
    private Integer Type;
    @JsonProperty("DurationText")
    private String DurationText;
    @JsonProperty("PartnerCode")
    private String PartnerCode;
    @JsonProperty("DurationDate")
    private String DurationDate;
    @JsonProperty("Signer")
    private String Signer;
    @JsonProperty("SignedDate")
    private String SignedDate;
    @JsonProperty("DepartmentCode")
    private String DepartmentCode;
    @JsonProperty("Implementer")
    private List<String> Implementer;
    @JsonProperty("DepartmentFollower")
    private List<String> DepartmentFollower;
    @JsonProperty("Follower")
    private List<String> Follower;
    @JsonProperty("NoAmount")
    private Integer NoAmount;
    @JsonProperty("Amount")
    private BigDecimal Amount;
    @JsonProperty("CurrencyType")
    private String CurrencyType;
    @JsonProperty("Appendix")
    private List<String> Appendix;
    @JsonProperty("File")
    private List<AttachmentsBtecDto> File;
    @JsonProperty("PartnerBankNumber")
    private String PartnerBankNumber;
    @JsonProperty("PartnerBankAccount")
    private String PartnerBankAccount;
    @JsonProperty("PartnerBankName")
    private String PartnerBankName;
    @JsonProperty("PaymentPlans")
    private List<PaymentTermDetailDto> PaymentPlans;
    @JsonProperty("EstimatePlans")
    private List<PaymentTermDetailDto> EstimatePlans;
}
