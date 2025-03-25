//package com.xdp.model;
//
//import jakarta.persistence.*;
//import lombok.*;
//import lombok.experimental.FieldDefaults;
//import lombok.experimental.SuperBuilder;
//import org.hibernate.annotations.GenericGenerator;
//
///**
// * Thông tin Báo cáo tài chính 3 năm gần nhất
// * */
//@Entity
//@Data
//@SuperBuilder
//@AllArgsConstructor
//@NoArgsConstructor
//@EqualsAndHashCode(callSuper = false)
//@FieldDefaults(level = AccessLevel.PRIVATE)
//public class FinancialStatement extends ExPersistableEntity<Long>{
//    @Id
//    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
//    @GeneratedValue(generator = "id")
//    private Long id;
//    Short type;// 1.Doanh thu 2.Lợi nhuận sau thuế 3.Lợi nhuận gộp 4.Tài sản ngắn hạn 5.Nợ ngắn hạn 6.Hàng tồn kho
//    Double finStmYear; // sô tiền thu được trong năm gần nhất
//    Double finStmtYear1;// sô tiền thu được trong năm gần nhất - 1
//    Double finStmtYear2; // sô tiền thu được trong năm gần nhất -2
//    @ManyToOne
//    @JoinColumn(name = "form_id")
//    SupplierPreQualificationForm supplierPreQualificationForm;
//}
