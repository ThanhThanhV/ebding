package com.xdp.model;

import com.xdp.dto.PriceStandardDto;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "price_standard") // bảng giá tiêu chuẩn hàng hóa vật tư
public class PriceStandard extends PersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String name; // "Tên*"
    private String currencyId; // "Loại tiền tệ"
    private String pricingCondition; // "Điều kiện tính"
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant startDate; // "Ngày bắt đầu"
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant endDate; // PriceStandardNgày Kết thúc"
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant approvedDate; // thời gian lúc được phê duyệt
    private Long processInstanceId;
    private String state;


    public static PriceStandard of(Long companyId, String uid, PriceStandardDto dto) {
        return PriceStandard.builder()
                .id(dto.getId())
                .companyId(companyId)
                .createBy(uid)
                .createDate(dto.getCreateDate())
                .updateBy(dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate())
                .updateBy(uid)
                .status(dto.getStatus())
                .modifiedDate(dto.getModifiedDate())
                .name(dto.getName()) // Fix: Corrected field reference
                .currencyId(dto.getCurrencyId())
                .pricingCondition(dto.getPricingCondition()) // Fix: Added missing field
                .startDate(dto.getStartDate()) // Fix: Assuming effectiveDate is startDate
                .endDate(dto.getEndDate()) // Fix: Assuming endDate exists in DTO
                .processInstanceId(dto.getProcessInstanceId())
                .state(dto.getState())
                .build();
    }

    public static PriceStandardDto toDto(PriceStandard entity) {
        return PriceStandardDto.builder()
                .id(entity.getId())
                .companyId(entity.getCompanyId())
                .createBy(entity.getCreateBy())
                .createDate(entity.getCreateDate())
                .updateBy(entity.getUpdateBy())
                .modifiedDate(entity.getModifiedDate())
                .name(entity.getName())
                .status(entity.getStatus())
                .currencyId(entity.getCurrencyId())
                .pricingCondition(entity.getPricingCondition())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .processInstanceId(entity.getProcessInstanceId())
                .state(entity.getState())
                .build();
    }

}