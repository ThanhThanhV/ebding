package com.xdp.model;

import com.xdp.dto.EvaluationVendorProcessDto;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
@Where(clause="status <> 0")
public class EvaluationVendorProcess extends ExPersistableEntity<Long>{
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String name;
    private String code;
    // Loại đánh giá hợp đồng
    // Vơi vendorEvaluationId = 1: Đánh giá nhà cung cấp trong quá trình thực hiện hợp đồng
    // Vơi vendorEvaluationId = 2: Đánh giá nhà cung cấp khi nghiệm thu hợp đồng
    private Long vendorEvaluationId;
    private String vendorId;
    private Long projectId;
    private String period;
    private Integer state;
    private String type;
    private Long reviewGroupId;

    public static EvaluationVendorProcess of(Long cid, String uid, EvaluationVendorProcessDto dto) {
        return EvaluationVendorProcess.builder()
                .code(dto.getCode())
                .vendorEvaluationId(dto.getVendorEvaluationId())
                .vendorId(dto.getVendorId())
                .projectId(dto.getProjectId())
                .period(dto.getPeriod())
                .name(dto.getName())
                .companyId(cid)
                .createBy(uid)
                .state(dto.getState())
                .type(dto.getType())
                .status(dto.getStatus())
                .reviewGroupId(dto.getReviewGroupId())
                .build();
    }

    public static EvaluationVendorProcessDto toDTO(Long cid, String uid, EvaluationVendorProcess dto) {
        return EvaluationVendorProcessDto.builder()
                .code(dto.getCode())
                .vendorEvaluationId(dto.getVendorEvaluationId())
                .vendorId(dto.getVendorId())
                .projectId(dto.getProjectId())
                .period(dto.getPeriod())
                .name(dto.getName())
//                .companyId(cid)
//                .createBy(uid)
                .state(dto.getState())
                .type(dto.getType())
                .status(dto.getStatus())
                .reviewGroupId(dto.getReviewGroupId())
                .build();
    }
}
