package com.xdp.model;

import com.xdp.dto.ProcurementRequestDto;
import com.xdp.dto.ProcurementRequestTaskDto;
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
    @GenericGenerator(name =     "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    @Column
    private String prCode;
    @Column
    private String prName;
    @Column
    private Long procurementPlanId;
    @Column
    private Integer prType;
    @Column
    private String prState;
    @Column
    private String priorityId;
    @Column
    private String orderTypeId;
    @Column(columnDefinition = "varchar(1000)")
    private String capitalSourceId;
    @Column
    private Date startDate;
    @Column
    private String requestUnitId;
    @Column
    private String requester;
    @Column(columnDefinition = "varchar(1000)")
    private String necessity;
    @Column
    private Long processInstanceId;
    @Column
    private String state;
    @Column(length = 5000)
    private String description;
    private String currencyCode;
    private Long fundId;

    //don vi phat sinh yeu cau
    private Long initiatingUnitId;
    //phap nhan ky hop dong mua sam
    private String signingVendorId;
    private Long projectId;

    public ProcurementRequestDto toDto(ProcurementRequest procurementRequest, List<ProcurementRequestItem> listProcurementRequestItem,
    ProcurementRequestTaskDto prt){
        return ProcurementRequestDto.builder()
                .id(procurementRequest.getId())
                .initiatingUnitId(procurementRequest.getInitiatingUnitId())
                .signingVendorId(procurementRequest.getSigningVendorId())
                .prCode(procurementRequest.getPrCode())
                .prName(procurementRequest.getPrName())
                .procurementPlanId(procurementRequest.getProcurementPlanId())
                .prState(procurementRequest.getPrState())
                .prType(procurementRequest.getPrType())
                .priorityId(procurementRequest.getPriorityId())
                .orderTypeId(procurementRequest.getOrderTypeId())
                .capitalSourceId(procurementRequest.getCapitalSourceId())
                .startDate(procurementRequest.getStartDate())
                .requestUnitId(procurementRequest.getRequestUnitId())
                .requester(procurementRequest.getRequester())
                .necessity(procurementRequest.getNecessity())
                .processInstanceId(procurementRequest.getProcessInstanceId())
                .state(procurementRequest.getState())
                .currencyCode(procurementRequest.getCurrencyCode())
                .listProcurementRequestItem(listProcurementRequestItem)
                .fundId(procurementRequest.getFundId())
                .description(procurementRequest.getDescription())
                .procurementRequestTaskDto(prt)
                .projectId(procurementRequest.getProjectId())
                .build();
    }
}
