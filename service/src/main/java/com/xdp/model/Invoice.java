package com.xdp.model;

import com.xdp.dto.InvoiceDto;
import com.xdp.dto.InvoiceItemDto;
import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "invoice")
@SQLDelete(sql = "UPDATE {h-schema}invoice  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class Invoice extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private String contractId;
    private String purchaseRequisitionId;
    private Long purchaseOrderId;
    private String purchaseOrderCode;
    private String vendorId;
    private String invoiceCode;
    private String invoiceNumber;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant issueDate;
    private String currencyCode;
    private BigDecimal totalAmount;

    private BigDecimal totalItemsAmount;
    private BigDecimal totalTaxAmount;
    private BigDecimal totalPaymentAmount;
    private BigDecimal actualAmountToPay;

    //infor from paymentInfor
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant actualPaymentDate;
    private BigDecimal remainingBalance;
    @Column(columnDefinition = "varchar(5000)")
    private String paymentDescription;
    @Column(columnDefinition = "varchar(5000)")
    private String note;
    //retation
    private Long paymentInforId;

    //fm
    private Long budgetSpendingId;
    private Long processInstanceId;
    private String state;

    private String symbol; // Ký hiệu hóa đơn
    private String electronicPath; // Đường dẫn hóa đơn điện tử
    private String lookupCode; // Mã tra cứu hóa đơn điện tử


    public InvoiceDto toDto(Invoice invoice, List<InvoiceItem> invoiceItemList) {
        InvoiceDto dto = new InvoiceDto();

        // Gán các thuộc tính từ invoice vào dto
        dto.setId(invoice.getId());
        dto.setSymbol(invoice.getSymbol());
        dto.setElectronicPath(invoice.getElectronicPath());
        dto.setLookupCode(invoice.getLookupCode());
        dto.setContractId(invoice.getContractId());
        dto.setPurchaseRequisitionId(invoice.getPurchaseRequisitionId());
        dto.setPurchaseOrderId(invoice.getPurchaseOrderId());
        dto.setPurchaseOrderCode(invoice.getPurchaseOrderCode());
        dto.setVendorId(invoice.getVendorId());
        dto.setInvoiceCode(invoice.getInvoiceCode());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setIssueDate(invoice.getIssueDate());
        dto.setCurrencyCode(invoice.getCurrencyCode());
        dto.setTotalAmount(invoice.getTotalAmount());
        dto.setTotalItemsAmount(invoice.getTotalItemsAmount());
        dto.setTotalTaxAmount(invoice.getTotalTaxAmount());
        dto.setTotalPaymentAmount(invoice.getTotalPaymentAmount());
        dto.setActualAmountToPay(invoice.getActualAmountToPay());
        dto.setProcessInstanceId(invoice.getProcessInstanceId());
        dto.setState(invoice.getState());

        // Thông tin thanh toán
        dto.setActualPaymentDate(invoice.getActualPaymentDate());
        dto.setRemainingBalance(invoice.getRemainingBalance());
        dto.setPaymentDescription(invoice.getPaymentDescription());
        dto.setNote(invoice.getNote());
        //fm
        dto.setBudgetSpendingId(invoice.getBudgetSpendingId());

        // Quan hệ với paymentInfoId
        dto.setPaymentInforId(invoice.getPaymentInforId());

        dto.setCreateBy(invoice.getCreateBy());
        dto.setUpdateBy(invoice.getUpdateBy());
        dto.setCreateDate(invoice.getCreateDate());
        dto.setModifiedDate(invoice.getModifiedDate());

        dto.setInvoiceItemListDto(invoiceItemList);

        return dto;
    }


}
