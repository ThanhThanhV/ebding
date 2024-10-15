package com.xdp.model;

import com.xdp.dto.ProcurementPlanDto;
import com.xdp.dto.ProcurementRequestDto;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import java.util.Date;
import java.util.List;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequest  extends PersistableEntity<Long> implements WorkflowProcess {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    @Column
    private String prCode;
    @Column
    private String prName;
    @Column
    private Long procurementPlanId;
    @Column
    private String prState;
    @Column
    private String priorityId;
    @Column
    private String orderTypeId;
    @Column
    private String capitalSourceId;
    @Column
    private Date startDate;
    @Column
    private Date endDate;
    @Column
    private String requestUnitId;
    @Column
    private String requester;
    @Column
    private String necessity;
    @Column
    private String workScope;
    @Column
    private Long processInstanceId;
    @Column
    private String state;
    @Column
    private String currencyCode;


    public ProcurementRequestDto toDto(ProcurementRequest procurementRequest, List<ProcurementRequestItem> listProcurementRequestItem){
        return ProcurementRequestDto.builder()
                .id(procurementRequest.getId())
                .prCode(procurementRequest.getPrCode())
                .prName(procurementRequest.getPrName())
                .procurementPlanId(procurementRequest.getProcurementPlanId())
                .prState(procurementRequest.getPrState())
                .priorityId(procurementRequest.getPriorityId())
                .orderTypeId(procurementRequest.getOrderTypeId())
                .capitalSourceId(procurementRequest.getCapitalSourceId())
                .startDate(procurementRequest.getStartDate())
                .endDate(procurementRequest.getEndDate())
                .requestUnitId(procurementRequest.getRequestUnitId())
                .requester(procurementRequest.getRequester())
                .necessity(procurementRequest.getNecessity())
                .workScope(procurementRequest.getWorkScope())
                .processInstanceId(procurementRequest.getProcessInstanceId())
                .state(procurementRequest.getState())
                .listProcurementRequestItem(listProcurementRequestItem)
                .build();
    }
}
