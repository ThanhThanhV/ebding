package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "single_contract")
@SQLDelete(sql = "UPDATE {h-schema}single_contract  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class SingleContract extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String contractNumber;
    @Column(columnDefinition = "nvarchar(500)")
    private String contractName;
    private String vendorCode;
    private String biddingCode;
    @Column(columnDefinition = "nvarchar(500)")
    private String biddingName;
    private BigDecimal biddingPrice;
    private String biddingCurrency;

    //    hình thức lựa chọn nhà thầu
    @Column(columnDefinition = "nvarchar(500)")
    private String biddingType;

    //    phương thức lựa chọn nhà thầu
    @Column(columnDefinition = "nvarchar(500)")
    private String vendorSelectionMethod;
    @Column(columnDefinition = "nvarchar(500)")
    private String requestUnit;

    @Column(columnDefinition = "nvarchar(500)")
    private String orderType; // loại đơn hàng
    @Column(columnDefinition = "nvarchar(500)")
    private String contractType; // loại hợp đồng
    private Integer warrantyPeriod; // thời hạn bảo hành
    @Column(columnDefinition = "nvarchar(500)")
    private String warrantyPeriodUnit; // đơn vị thời hạn bảo hành
    @Column(columnDefinition = "nvarchar(1000)")
    private String note;

    private String partCode;
    //bên A
    @Column(columnDefinition = "nvarchar(500)")
    private String companyNameA;
    @Column(columnDefinition = "nvarchar(500)")
    private String addressA;
    @Column(columnDefinition = "nvarchar(500)")
    private String pronounceA; // danh xưng
    @Column(columnDefinition = "nvarchar(500)")
    private String representA; // đại diện
    @Column(columnDefinition = "nvarchar(500)")
    private String userNameA;
    private String roleA;
    @Column(columnDefinition = "nvarchar(500)")
    private String authorNumberA; // Theo ủy quyền số
    private Date authorDateA; // ngày ủy quyền
    private String phoneNumberA;
    private String faxA;
    private String bankNumberA;
    @Column(columnDefinition = "nvarchar(500)")
    private String bankA;
    @Column(columnDefinition = "nvarchar(500)")
    private String bankBranchA;
    private String taxCodeA;
    //bên B
    @Column(columnDefinition = "nvarchar(500)")
    private String companyNameB;
    private String companyCodeB;
    @Column(columnDefinition = "nvarchar(500)")
    private String addressB;
    @Column(columnDefinition = "nvarchar(500)")
    private String representB; // đại diện
    private String phoneNumberB;
    @Column(columnDefinition = "nvarchar(500)")
    private String roleB;
    private String faxB;
        @Column(columnDefinition = "nvarchar(500)")
    private String bankNumberB;
    @Column(columnDefinition = "nvarchar(500)")
    private String bankB;
    @Column(columnDefinition = "nvarchar(500)")
    private String bankOwner;
    @Column(columnDefinition = "nvarchar(500)")
    private String bankBranchB;
    @Column(columnDefinition = "nvarchar(500)")
    private String bankAddressB;
    private String taxCodeB;
    // liên danh
    @Column(columnDefinition = "nvarchar(500)")
    private Boolean jointName; // có liên danh hay k
    @Column(columnDefinition = "nvarchar(500)")
    private String companyNameJoint;
    @Column(columnDefinition = "nvarchar(500)")
    private String addressJoint;
    @Column(columnDefinition = "nvarchar(500)")
    private String representJoint; // đại diện
    private String phoneNumberJoint;
    @Column(columnDefinition = "nvarchar(500)")
    private String roleJoint;
    private String faxJoint;
    private String bankNumberJoint;
    @Column(columnDefinition = "nvarchar(500)")
    private String bankJoint;
    @Column(columnDefinition = "nvarchar(500)")
    private String bankBranchJoint;
    @Column(columnDefinition = "nvarchar(500)")
    private String bankAddressJoint;
    private String taxCodeJoint;

    //Thông tin thanh toán
    @Column(columnDefinition = "nvarchar(500)")
    private String guaranteeValidity; // hiệu lực bảo lãnh
    private String bidCoverValue; // giá trị đảm bảo dự thầu
    private BigDecimal provisionalValue; //Giá trị tạm tính
    private Integer processTime; // thời gian đảm bảo thực hiện hợp đồng
    @Column(columnDefinition = "nvarchar(500)")
    private String processTimeUnit; //
    private String currencyPay; // đồng tiền thanh toán
    @Column(columnDefinition = "nvarchar(500)")
    private String paymentMethod;
    @Column(columnDefinition = "nvarchar(1000)")
    private String deliveryTime; // thời hạn thực hiện gợp đồng
    @Column(columnDefinition = "nvarchar(500)")
    private String deliveryUnit;
    @Column(columnDefinition = "nvarchar(500)")
    private String mileStone; // mốc thời gian
    private Integer validContract;
    @Column(columnDefinition = "nvarchar(500)")
    private String validContractUnit;
    private Integer paymentTime; // số lần thanh toán
    private String warehouse; // kho nhập
    private String incontermType; // kho nhập
    private String incontermVersion; // kho nhập
    @Column(columnDefinition = "nvarchar(500)")
    private String locationRecieve; // kho nhập
    @Column(columnDefinition = "nvarchar(500)")
    private String contactWareHouse; // kho nhập
    @Column(columnDefinition = "nvarchar(500)")
    private String needDocument;

    //chi tiết điều khoản thanh toán
    @Column(columnDefinition = "nvarchar(500)")
    private String paymentDetail;
    private Date signDay; // ngày kí
    private String letterNumber; // số công văn
    private String promulgateNumber; // số công văn
    private String attachments;
    private String state;
    private String syncStatus;
    private String syncEPOStatus;
    private String poCode;
    private String poNumber;
    private Boolean active;
    private String versionBidding;
}
