package com.xdp.model;

import com.xdp.dto.BiddingEvaluationDto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.util.Date;

//@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_evaluation")
@SQLDelete(sql = "UPDATE {h-schema}bidding_evaluation  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingEvaluation extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String biddingPackageCode;
    private String code;
    private String name;
    private String vendorCode;
    private Date submitDate;
    private String state;

    //vì chưa có thiết lập bộ tiêu chí đánh giá, nên sẽ fix cứng tạm các tiêu chí đánh giá tại đây,
    // sau này sẽ cập nhật từ bảng cấu hình
    //đápứng đường kiính
    private Boolean hasCriteriaDiameter;
    //đáp ứng độ rộng tán
    private Boolean hasCriteriaSpread;
    //đáp ứng chiều cao
    private Boolean hasCriteriaHeight;
    //khác
    private Boolean hasCriteriaOther;
    //đáp ứng thời gian giao hàng
    private Date criteriaDeliveryTime;
    //đáp ứng phương thức thanh toán
    private Boolean hasCriteriaPaymentMethod;
    //tỉ lệ tạm ứng
    private Double advanceRate;
    //thời gian thanh toán theo tiến độ
    private Double paymentTime;

    //đánh giá của từng tiêu chí do người đùng đánh giá
    private Boolean isPassDiameter;
    private Boolean isPassSpread;
    private Boolean isPassHeight;
    private Boolean isPassOther;
    private Boolean isPassDeliveryTime;
    private Boolean isPassPaymentMethod;


    public static BiddingEvaluation of(Long cid, String uid, BiddingEvaluationDto dto) {
        return BiddingEvaluation.builder()
                .id(dto.getId() == null ? null : dto.getId())
                .companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId())
                .createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy())
                .createDate(dto.getCreateDate() == null ? new Date() : dto.getCreateDate())
                .updateBy(dto.getUpdateBy() == null ? uid : dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate() == null ? new Date() : dto.getModifiedDate())
                .status(dto.getStatus() == null ? 1 : dto.getStatus())
                .biddingPackageCode(dto.getBiddingPackageCode())
                .code(dto.getCode())
                .name(dto.getName())
                .vendorCode(dto.getVendorCode())
                .submitDate(dto.getSubmitDate())
                .state(dto.getState())
                .build();
    }

}
