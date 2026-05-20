package com.xdp.dto.fm;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Thiet lap: Cau hinh tich hop Mapping
public class IntegrationConfigMappingDTO extends XDPBaseDTO {

    // ID Cau hinh tich hop
    Long integrationConfigId;

    // Gia tri Nguon (Gia tri nhap vao theo Nghiep vu Lay theo Nguon phan he va Nguon doi tuong nghiep vu)
    String sourceValue;

    // Gia tri Dich (Gia tri nhap vao theo Nghiep vu Lay theo Dich phan he va Dich doi tuong nghiep vu)
    String targetValue;

    public IntegrationConfigMappingDTO(Long id, Long integrationConfigId, String sourceValue, String targetValue,
                                       Instant createDate, String createBy, Instant modifiedDate, String updateBy,
                                       Long version, Long companyId, Integer status) {
        this.id = id;
        this.integrationConfigId = integrationConfigId;
        this.sourceValue = sourceValue;
        this.targetValue = targetValue;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.companyId = companyId;
        this.status = status;
    }

}
