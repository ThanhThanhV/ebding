package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xdp.model.PurchaseOrderItem;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
//@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseOrderDTO {
    private Long id;
    private String purchaseOrderCode;
    private String purchaseOrderName;
    private Long documentTypeId;
    private Integer objectType;
    private Long refId;
    private Long orderTypeId;
    private Integer purchaseOrderStageId;
    private Date orderDate;
    private Date documentDate;
    private Long vendorId;
    private Long termId;
    private Date pricingDate;
    private Long currencyId;
    private BigDecimal exchangeRate;
    private Long requesterId;
    private Long responsibleId;
    private String description;
    private BigDecimal localTotalPrice;
    private BigDecimal transactionTotalPrice;
    private Integer status;
    private List<PurchaseOrderItem> purchaseOrderItemList;

//    private String requesterName;
//    private String responsibleName;
//    private String currencyName;
//    private List<DetailPriceListDTO> detailPriceList;
//    private BigDecimal invoiceAmount;
//    private BigDecimal paidAmount;
//    private Long poRef;
//    private Boolean isReturn;

    private Long processInstanceId;
    private String state;
    private String poState;
    }

