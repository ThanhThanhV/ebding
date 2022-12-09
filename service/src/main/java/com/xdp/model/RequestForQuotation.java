package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "request_for_quotation")
public class RequestForQuotation extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String rfqNumber;
    private String rfqType;
    private String prNumber;
    private String vendor;
//    BU_SORT1
    private String vendorShortName;
//    MC_NAME2
    private String vendorFullName;
    private String email;
    private String phoneNumber;
    private String city;
    private String street;
    //    MST
    private String taxIdentificationNumber;
    //    Country for telephone
    private String internationalCallingCode;
    private Date quotationDeadline;
    private String state;
    private String rfqTitle;
    private String divisionRefNo;
//    cost estimator
    private String estimator;
    private Date publishDate;
    private String currencyCode;
    private BigDecimal netTotalCost;
    private BigDecimal otherCost;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private BigDecimal vatAmount;
    private Integer vatPercent;
    private String otherCostRemark;
}
