package com.xdp.model;

import com.xdp.dto.BiddingEvaluationDto;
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

import java.time.Instant;

//@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_evaluation")
@SQLDelete(sql = "UPDATE {h-schema}bidding_evaluation  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BiddingEvaluation extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private String biddingPackageCode;
    private String code;
    private String name;
    private String vendorCode;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant submitDate;
    private String state;
    //đáp ứng thời gian giao hàng
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant criteriaDeliveryTime;
    //đáp ứng phương thức thanh toán
    private Boolean isPayment;
    //tỉ lệ tạm ứng
    private Double advanceRate;
    //thời gian thanh toán theo tiến độ
    private Double paymentTime;
    private String beState;

    private Long processInstanceId;


    public static BiddingEvaluation of(Long cid, String uid, BiddingEvaluationDto dto) {
        return BiddingEvaluation.builder()
                .id(dto.getId() == null ? null : dto.getId())
                .companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId())
                .createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy())
                .createDate(dto.getCreateDate() == null ? Instant.now() : dto.getCreateDate())
                .updateBy(dto.getUpdateBy() == null ? uid : dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate() == null ? Instant.now() : dto.getModifiedDate())
                .status(dto.getStatus() == null ? 1 : dto.getStatus())
                .biddingPackageCode(dto.getBiddingPackageCode())
                .code(dto.getCode())
                .name(dto.getName())
                .processInstanceId(dto.getProcessInstanceId())
                .vendorCode(dto.getVendorCode())
                .submitDate(dto.getSubmitDate())
                .state(dto.getState())
                .build();
    }

}
