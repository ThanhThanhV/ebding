package com.xdp.model;


import com.xdp.dto.CostEstimatingDto;
import com.xdp.event.AuditTrailListener;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.repository.PurchaseRequisitionRepository;
import com.xdp.utils.StringFormat;
import com.xdp.workflow.sdk.model.WorkflowProcess;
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
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "cost_estimating")
@SQLDelete(sql = "UPDATE {h-schema}cost_estimate SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class CostEstimating extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String code;
    private String name;
    private String biddingPackageId;
    private Date estimateDate;
    private String estimateUserId;
    private Long orgEstimateUserId;
    private String description;
    private String state;
    private BigDecimal totalEstimatedPrice;
    private String ceState;
    private Long processInstanceId;

    public static CostEstimating of(Long cid, String uid, CostEstimatingDto dto) {
        return CostEstimating.builder()
                .id(dto.getId() == null ? null : dto.getId())
                .companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId())
                .createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy())
                .createDate(dto.getCreateDate() == null ? new Date() : dto.getCreateDate())
                .updateBy(dto.getUpdateBy() == null ? uid : dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate() == null ? new Date() : dto.getModifiedDate())
                .status(dto.getStatus() == null ? 1 : dto.getStatus())
                .code(dto.getCode())
                .name(dto.getName())
                .biddingPackageId(dto.getBiddingPackageId())
                .estimateDate(dto.getEstimateDate())
                .estimateUserId(dto.getEstimateUserId())
                .orgEstimateUserId(dto.getOrgEstimateUserId())
                .description(dto.getDescription())
                .totalEstimatedPrice(dto.getTotalEstimatedPrice())
                .state(dto.getState())
                .processInstanceId(dto.getProcessInstanceId())
                .ceState(dto.getCeState() == null ? "NEW" : dto.getState())
                .build();
    }

}
