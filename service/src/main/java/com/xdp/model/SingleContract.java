package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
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
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "single_contract")
@SQLDelete(sql = "UPDATE {h-schema}single_contract  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class SingleContract extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String contractNumber;
    @Column(columnDefinition = "varchar(500)")
    private String contractName;
    private String vendorCode;
    private String biddingCode;
    @Column(columnDefinition = "varchar(500)")
    private String biddingName;
    private BigDecimal biddingPrice;
    private String biddingCurrency;

    //    hình thức lựa chọn nhà thầu
    @Column(columnDefinition = "varchar(500)")
    private String biddingType;

    //    phương thức lựa chọn nhà thầu
    @Column(columnDefinition = "varchar(500)")
    private String vendorSelectionMethod;
    @Column(columnDefinition = "varchar(500)")
    private String requestUnit;

    @Column(columnDefinition = "varchar(500)")
    private String orderType; // loại đơn hàng
    @Column(columnDefinition = "varchar(500)")
    private String contractType; // loại hợp đồng
    private Integer warrantyPeriod; // thời hạn bảo hành
    @Column(columnDefinition = "varchar(500)")
    private String warrantyPeriodUnit; // đơn vị thời hạn bảo hành

    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant effectiveDate;         // Ngày hiệu lực
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expirationDate;        // Ngày hết hiệu lực

    @Column(columnDefinition = "varchar(1000)")
    private String note;

    private String partCode;
    //bên A
    @Column(columnDefinition = "varchar(500)")
    private String companyNameA;
    @Column(columnDefinition = "varchar(500)")
    private String addressA;
    @Column(columnDefinition = "varchar(500)")
    private String pronounceA; // danh xưng
    @Column(columnDefinition = "varchar(500)")
    private String representA; // đại diện
    @Column(columnDefinition = "varchar(500)")
    private String userNameA;
    private String roleA;
    @Column(columnDefinition = "varchar(500)")
    private String authorNumberA; // Theo ủy quyền số
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant authorDateA; // ngày ủy quyền
    private String phoneNumberA;
    private String faxA;
    private String bankNumberA;
    @Column(columnDefinition = "varchar(500)")
    private String bankA;
    @Column(columnDefinition = "varchar(500)")
    private String bankBranchA;
    private String taxCodeA;
    //bên B
    @Column(columnDefinition = "varchar(500)")
    private String companyNameB;
    private String companyCodeB;
    @Column(columnDefinition = "varchar(500)")
    private String addressB;
    @Column(columnDefinition = "varchar(500)")
    private String representB; // đại diện
    private String phoneNumberB;
    @Column(columnDefinition = "varchar(500)")
    private String roleB;
    private String faxB;
        @Column(columnDefinition = "varchar(500)")
    private String bankNumberB;
    @Column(columnDefinition = "varchar(500)")
    private String bankB;
    @Column(columnDefinition = "varchar(500)")
    private String bankOwner;
    @Column(columnDefinition = "varchar(500)")
    private String bankBranchB;
    @Column(columnDefinition = "varchar(500)")
    private String bankAddressB;
    private String taxCodeB;
    // liên danh
    @Column(columnDefinition = "varchar(500)")
    private Boolean jointName; // có liên danh hay k
    @Column(columnDefinition = "varchar(500)")
    private String companyNameJoint;
    @Column(columnDefinition = "varchar(500)")
    private String addressJoint;
    @Column(columnDefinition = "varchar(500)")
    private String representJoint; // đại diện
    private String phoneNumberJoint;
    @Column(columnDefinition = "varchar(500)")
    private String roleJoint;
    private String faxJoint;
    private String bankNumberJoint;
    @Column(columnDefinition = "varchar(500)")
    private String bankJoint;
    @Column(columnDefinition = "varchar(500)")
    private String bankBranchJoint;
    @Column(columnDefinition = "varchar(500)")
    private String bankAddressJoint;
    private String taxCodeJoint;

    //Thông tin thanh toán
    @Column(columnDefinition = "varchar(500)")
    private String guaranteeValidity; // hiệu lực bảo lãnh
    private String bidCoverValue; // giá trị đảm bảo dự thầu
    private BigDecimal provisionalValue; //Giá trị tạm tính
    private Integer processTime; // thời gian đảm bảo thực hiện hợp đồng
    @Column(columnDefinition = "varchar(500)")
    private String processTimeUnit; //
    private String currencyPay; // đồng tiền thanh toán
    @Column(columnDefinition = "varchar(500)")
    private String paymentMethod;
    @Column(columnDefinition = "varchar(1000)")
    private String deliveryTime; // thời hạn thực hiện gợp đồng
    @Column(columnDefinition = "varchar(500)")
    private String deliveryUnit;
    @Column(columnDefinition = "varchar(500)")
    private String mileStone; // mốc thời gian
    private Integer validContract;
    @Column(columnDefinition = "varchar(500)")
    private String validContractUnit;
    private Integer paymentTime; // số lần thanh toán
    private String warehouse; // kho nhập
    private String incontermType; // kho nhập
    private String incontermVersion; // kho nhập
    @Column(columnDefinition = "varchar(1000)")
    private String locationRecieve; // kho nhập
    @Column(columnDefinition = "varchar(500)")
    private String contactWareHouse; // kho nhập
    @Column(columnDefinition = "varchar(500)")
    private String needDocument;

    //chi tiết điều khoản thanh toán
    @Column(columnDefinition = "varchar(500)")
    private String paymentDetail;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant signDay; // ngày kí
    private String letterNumber; // số công văn
    private String promulgateNumber; // số công văn
    @Column(columnDefinition = "text")
    private String attachments;
    private String contractState;
    private String syncStatus;
    private String syncEPOStatus;
    private String poCode;
    private String poNumber;
    private Boolean active;
    private String versionBidding;

    //thêm đối tượng tham chiếu
    private String referenceId;
    private Long relatedContractsId; //id từ CRM
    private Long purchaseRequestId;

    //truong bo sung moi
    private String emailA;
    private String emailB;
    private String authorNumberB;
    private String authorDateB;
    private String deadlineSubmitContract;
    private String formContractPerformanceGuarantee;
    private String validity;
    private String repaymentPeriod;
    private String requiredInspection;
    private String requiredInsurance;
    private String requiredWarranty;
    private String timeResolveDisputes;
    private String disputeResolutionMechanism;
    private String otherContent;
    // quy trinh
    private String state;
    private Long processInstanceId;

}
