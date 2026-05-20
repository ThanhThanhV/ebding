package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.utils.enums.BpVendorStateEnum;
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
@Table(name = "bidding_package_vendor")
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_vendor SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BiddingPackageVendor extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    private String biddingPackageCode;
    private String code;
    @Column(columnDefinition = "varchar(1000)")
    private String formalName;
    @Column(columnDefinition = "varchar(200)")
    private String address;
    @Column(columnDefinition = "varchar(1000)")
    private String shortName;
    private String taxIdentificationNumber;
    @Column(columnDefinition = "varchar(255)")
    private String representative; // người đại diện
    private String email;
    private String phoneNumber;
    private String state; //CONFIRMED, REJECTED, PENDING, DRAFT - default
    private String userId;
    // for policy deploy
    private String policyDeployId;
    private Instant submitDate;
    private String submitMethod; // Trực tuyến / Chuyển phát
    private String pushLetterState; // PUBLISHED - đã gửi công văn, WAITING - chưa gửi công văn
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant boughtDate; // thời điểm nhà thầu mua hồ sơ mời thầu/hồ sơ yêu cầu
    // nguồn tạo
    @Column(insertable = true, updatable = false)
    private String createSource; // nguồn tạo eg: SHORT_LIST, MANUAL, REGISTRY
    private String evaluationState; // trạng thái đánh giá -> BpVendorEvaluationStateEnum

    // xử lý tình huống
    private String situation; // tình huống, null là thông thường: mời đàm phán, chào lại giá: HsMethodEnum
    private String situationState; // trạng thái tình huống: SituationStateEnum
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant situationSubmitDate; // ngày báo giá
    private String situationSubmitMethod; // hình thức báo giá
    private String partCodes; // Số phần dạng ;1;2;3;4 là số phần theo xử lý tình huống
    private String groupVersion; // phiên báo giá, số lượt báo giá
    @Column(columnDefinition = "varchar(1000)")
    private String rejectReason; // lý do từ chối

    //su dung trong goi mua sam
    private BigDecimal quotedPriceWithVAT; //gia chao ban da bao gom thue VAT
    private Integer vendorRank; //xep hang

    // Tạo thêm -> linhtt
    private Long vendorRatingId; // ASL or BSL
    private Integer contractedGoodsServices; // Hàng hoá dịch vụ có hợp đồng nguyên tắc không?
    private String selectionReason;//Lí do lựa chọn nhà cung cấp;

    public String getStateDisplay() {
        return BpVendorStateEnum.getLocaleKey(this.state);
    }
}
