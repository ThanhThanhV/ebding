package com.xdp.model;

import com.xdp.dto.ProcurementRequestTaskDto;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestTask extends PersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String process;

    private String required;

    private String requestId;

    private String responsibleId;

    private String handlerId;

    private String supervisorId;

    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant startDate;

    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant endDate;

    private Long procurementRequestId;

    public ProcurementRequestTaskDto toDTO(Long cid, String uid, ProcurementRequestTask dto) {
        return ProcurementRequestTaskDto.builder()
                .id(dto.getId())
                .process(dto.getProcess())
                .required(dto.getRequired())
                .requestId(dto.getRequestId())
                .responsibleId(dto.getResponsibleId())
//                .handlerId(dto.getHandlerId())
//                .supervisorId(dto.getSupervisorId())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .procurementRequestId(dto.getProcurementRequestId())
                .build();
    }

    public ProcurementRequestTask of(Long cid, String uid, ProcurementRequestTaskDto dto) {
        return ProcurementRequestTask.builder()
//                .id(dto.getId())
                .process(dto.getProcess())
                .required(dto.getRequired())
                .requestId(dto.getRequestId())
                .responsibleId(dto.getResponsibleId())
//                .handlerId(dto.getHandlerId())
//                .supervisorId(dto.getSupervisorId())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .build();
    }
}
