package com.xdp.model;

import com.xdp.dto.RequestForQuotationDto;
import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "request_for_quotation")
@SQLDelete(sql = "UPDATE {h-schema}request_for_quotation  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class RequestForQuotation extends ExPersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private String prNumber;
    //    BU_SORT1
    @Column(columnDefinition = "varchar(255)")
    private String vendorShortName;
    //    MC_NAME2
    @Column(columnDefinition = "varchar(255)")
    private String email;
    private String phoneNumber;
    private String city;
    private String street;
    //    MST
    private String taxIdentificationNumber;
    //    Country for telephone
    private String internationalCallingCode;
    @Column(columnDefinition = "varchar(255)")
    private String rfqTitle;
    private String divisionRefNo;
    //    cost estimator
    private String estimator;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant publishDate;
    private BigDecimal netTotalCost;
    private BigDecimal otherCost;
    private BigDecimal totalAmount;
    @Column(columnDefinition = "varchar(255)")
    private String totalAmountInWord;
    private BigDecimal vatAmount;
    private BigDecimal vatPercent;
    @Column(columnDefinition = "varchar(255)")
    private String otherCostRemark;
    private String name2;
    private String name3;
    private String name4;
    private String evaluationResult; // kết quả đánh giá đạt / không đạt

    //rfq new
    private String purchaseRequisitionId;
    private String biddingPackageId;
    private String biddingPackageName;
    private String biddingPackageCode;
    private String rfqNumber;
    private String vendor;
    private String vendorFullName;
    private String name;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant quotationDeadline;
    private String rfqType;
    private String description;
    private String generalRequirement;
    private String currencyCode;
    private String state;

    public RequestForQuotationDto toDto(RequestForQuotation rfq, List<RequestForQuotationItem> requestForQuotationItemList){
        return RequestForQuotationDto.builder()
                .requestForQuotationItemList(requestForQuotationItemList)
                .build();


    }
}
