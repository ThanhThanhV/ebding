package com.xdp.model;

import com.xdp.dto.EvaluationVendorProcessDto;
import com.xdp.utils.enums.EvaluationType;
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

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "evaluation_vendor_process")
@SQLDelete(sql = "UPDATE {h-schema}evaluation_vendor_process  SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class EvaluationVendorProcess extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String name;
    private String code;
    // Loại đánh giá hợp đồng
    @Enumerated(EnumType.STRING)
    private EvaluationType evaluationType;
    private String vendorId;
    private Long projectId;
    private String period;
    private String state;
    Long processInstanceId;
    private String type;
    private Long reviewGroupId;

    public static EvaluationVendorProcess of(Long cid, String uid, EvaluationVendorProcessDto dto) {
        return EvaluationVendorProcess.builder()
                .code(dto.getCode())
                .evaluationType(EvaluationType.fromCodeToValue(dto.getEvaluationType()))
                .vendorId(dto.getVendorId())
                .projectId(dto.getProjectId())
                .period(dto.getPeriod())
                .name(dto.getName())
                .companyId(cid)
                .createBy(uid)
                .state(dto.getState())
                .processInstanceId(dto.getProcessInstanceId())
                .type(dto.getType())
                .status(dto.getStatus())
                .reviewGroupId(dto.getReviewGroupId())
                .build();
    }

    public static EvaluationVendorProcessDto toDTO(EvaluationVendorProcess dto) {
        return EvaluationVendorProcessDto.builder()
                .id(dto.getId())
                .name(dto.getName())
                .type(dto.getType())
                .state(dto.getState())
                .code(dto.getCode())
                .evaluationType(EvaluationType.fromValueToCode(dto.getEvaluationType()))
                .vendorId(dto.getVendorId())
                .projectId(dto.getProjectId())
                .period(dto.getPeriod())
                .name(dto.getName())
                .processInstanceId(dto.getProcessInstanceId())
//                .companyId(cid)
//                .createBy(uid)
                .state(dto.getState())
                .type(dto.getType())
                .status(dto.getStatus())
                .reviewGroupId(dto.getReviewGroupId())
                .build();
    }
}
