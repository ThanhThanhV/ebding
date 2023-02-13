package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "purchase_requisition")
public class PurchaseRequisition extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
//    so don hang
    private String divisionRefNo;
//    ma don hang
    private String prNumber;
    @Column(columnDefinition = "nvarchar(255)")
    private String name;
    private Date requestDate;
    private String prType;
    private String priority;
    private String requesterUnit;
    private String requester;
    private String actor;
    private String buyer;
    private String state;
    private BigDecimal durationOfContract;
    private Date approvedDate;
    private String financialSources;
    @Column(columnDefinition = "nvarchar(255)")
    private String purpose;
    private String baseProposition;
    private String necessaryDocument;
    //    cost estimate information
    private BigDecimal estimatedAmount;
    private Date estimatedApplyPlan;
    private BigDecimal estimatedReleasedNumber;
    private String estimator;
    private String costEstStatus;
    private Date costEstRequestReceiving;
    private Date costEstRequestCompleting;
    private Date costEstUpdate;
    //    exchange rate information
    private BigDecimal exchangeRate;
    private Date exchangeRateDate;
    @Column(columnDefinition = "nvarchar(255)")
    private String remark;
    //    tax information
    private BigDecimal totalBaseAmount;
    private BigDecimal preTaxTotal;
    private String logisticTaxCode;
    private BigDecimal taxPercentage;
    private BigDecimal taxTotal;
    private BigDecimal generalTaxAmount;
    private BigDecimal logisticCostAmount;
    private String contractType;
    @Column(columnDefinition = "nvarchar(255)")
    private String generalComment;
    private String processState;
    private String costEstimateRefNo;
    private Date costEstimateSigning;
    private String currencyCode;
    private String costEstimateProcessing;
}
