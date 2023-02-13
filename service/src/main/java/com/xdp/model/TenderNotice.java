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
//import javax.persistence.Entity;
//import javax.persistence.GeneratedValue;
//import javax.persistence.Id;
//import javax.persistence.Table;
//
//@Entity
//@Data
//@SuperBuilder
//@AllArgsConstructor
//@NoArgsConstructor
//@EqualsAndHashCode(callSuper = false)
//@Table(name = "tender_notice")
//public class TenderNotice  extends PersistableEntity<String> {
//    @Id
//    @GeneratedValue(generator = "uuid")
//    @GenericGenerator(name = "uuid", strategy = "uuid")
//    private String id;
//    private String code;
//    private String nameBidding;
//    private String typeBidding;
//    private String name; //tên dự án/dự toán mua sắm
//    private String typeContract; // loại hợp đồng
//    private String timeContract;// thời gian thực hiện hợp đồng
//    private String DecisionApproved; // Quyết định phê duyệt
//    private String authority; // Cấp thẩm quyền
//    private String releaseDate; // ngày ban hành
//    private String startSelectVendorDate; // thời gian tổ chức lựa chọn nhà thầu
//    private String selectVendorType; //hình thức lựa chọn nhà thầu
//    private String selectVendorMethod; // phương thức lựa chọn nhà thầu
//    private String code;
//    private String code;
//    private String code;
//    private String code;
//    private String code;
//
//}
