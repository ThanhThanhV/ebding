package com.xdp.model;

import com.xdp.dto.ProcurementRequestDto;
import com.xdp.dto.ProcurementRequestTaskDto;
import com.xdp.lib.models.PersistableEntity;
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
public class ProcurementRequestTask extends PersistableEntity<Long> {
    @Id
    @GenericGenerator(name =     "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private String process;

    private String required;

    private String requestId;

    private String responsibleId;

    private String handlerId;

    private String supervisorId;

    private Date startDate;

    private Date endDate;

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
