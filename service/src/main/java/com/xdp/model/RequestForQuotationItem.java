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
@Table(name = "request_for_quotation_item")
public class RequestForQuotationItem extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String prNumber;
    private String rfqNumber;
    private String itemNumber;
    //    number item line of pr in rfq
    private Integer prItemNumber;
    private String materialCode;
    //   short text
    private String name;
    //   long text
    private String description;
    private String remark;
    private Date plannedDeliveryTime;
    private Integer quantity;
    private String unit;
    private BigDecimal netPrice;
    private Integer perUnit;
    //    currency
    private String currencyCode;
    private BigDecimal otherCost;
    private BigDecimal netTotalAmount;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private String serialNumber;
    private String oem;
}