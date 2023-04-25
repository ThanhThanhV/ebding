//package com.xdp.model;
//
//import com.xdp.lib.models.PersistableEntity;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.EqualsAndHashCode;
//import lombok.NoArgsConstructor;
//import lombok.experimental.SuperBuilder;
//import org.hibernate.annotations.GenericGenerator;
//
//import javax.persistence.*;
//
//@Entity
//@Data
//@SuperBuilder
//@AllArgsConstructor
//@NoArgsConstructor
//@EqualsAndHashCode(callSuper = false)
//@Table(name = "single_contract")
//public class SingleContract extends PersistableEntity<String> {
//    @Id
//    @GeneratedValue(generator = "uuid")
//    @GenericGenerator(name = "uuid", strategy = "uuid")
//    private String id;
//    private String contractNumber;
//    private String contractName;
//    private String biddingCode;
//    private String biddingName;
//    private String biddingPrice;
//    private String biddingCurrency;
//    private String orderType; // loại đơn hàng
//    private String contractType; // loại hợp đồng
//    private String contractProcess; // thời gian thực hiện hợp đồng
//    private String contractProcessUnit; // đơn vị thời gian
//    private String deliveryTime; // thời hạn giao hàng
//    private String deliveryTimeUnit; // đơn vị thời hạn giao hàng
//    private String warrantyPeriod; // thời hạn bảo hành
//    private String warrantyPeriodUnit; // đơn vị thời hạn bảo hành
//    private String note;
//
//    private String partCode;
//    //bên A
//    private String companyNameA;
//    private String addressA;
//    private String pronounceA; // danh xưng
//    private String representA; // đại diện
//    private String roleA;
//    private String authorNumberA; // Theo ủy quyền số
//    private String authorDateA; // ngày ủy quyền
//    private String phoneNumberA;
//    private String faxA;
//    private String bankNumberA;
//    private String bankA;
//    private String bankBranchA;
//    private String taxCodeA;
//    //bên B
//    private String companyNameB;
//    private String addressB;
//    private String representB; // đại diện
//    private String phoneNumberB;
//    private String roleB;
//    private String faxB;
//    private String bankNumberB;
//    private String bankB;
//    private String bankBranchB;
//    private String bankAddressB;
//    private String taxCodeB;
//    // liên danh
//    private Boolean jointName; // có liên danh hay k
//    private String companyNameJoint;
//    private String addressJoint;
//    private String representJoint; // đại diện
//    private String phoneNumberJoint;
//    private String roleJoint;
//    private String faxJoint;
//    private String bankNumberJoint;
//    private String bankJoint;
//    private String bankBranchJoint;
//    private String bankAddressJoint;
//    private String taxCodeJoint;
//
//}
