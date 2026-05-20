package com.xdp.dto.fm;

import com.xdp.dto.fm.request.IntegrationConfigMappingRequest;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.Map;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Thiet lap: Cau hinh tich hop
public class IntegrationConfigDTO extends XDPBaseDTO {

    // Nguon phan he (VD: md-service)
    String sourceModule;

    // Nguon doi tuong nghiep vu (VD: orgCode - Co cau to chuc)
    String sourceBusinessObject;

    // Ten Nguon doi tuong nghiep vu (VD: orgCode - Co cau to chuc)
    String sourceBusinessObjectName;

    // Dich phan he (VD: fm-service)
    String targetModule;

    // Dich doi tuong nghiep vu (VD: fundCenterCode - Trung tam ngan sach)
    String targetBusinessObject;

    // Ten Dich doi tuong nghiep vu (VD: orgCode - Co cau to chuc)
    String targetBusinessObjectName;

    IntegrationConfigMappingRequest mappingRequest;

    // Gia tri chuyen doi
    Map<String, String> conversionValue;

    public IntegrationConfigDTO(Long id, String sourceModule, String sourceBusinessObject,
                                String targetModule, String targetBusinessObject, Integer status,
                                Instant createDate, String createBy, Instant modifiedDate, String updateBy,
                                Long version, Long companyId) {
        this.id = id;
        this.sourceModule = sourceModule;
        this.sourceBusinessObject = sourceBusinessObject;
        this.targetModule = targetModule;
        this.targetBusinessObject = targetBusinessObject;
        this.status = status;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.companyId = companyId;
    }

    public IntegrationConfigDTO(Long id, String sourceModule, String sourceBusinessObject, String sourceBusinessObjectName,
                                String targetModule, String targetBusinessObject, String targetBusinessObjectName,
                                Integer status, Instant createDate, String createBy, Instant modifiedDate, String updateBy,
                                Long version, Long companyId) {
        this.id = id;
        this.sourceModule = sourceModule;
        this.sourceBusinessObject = sourceBusinessObject;
        this.sourceBusinessObjectName = sourceBusinessObjectName;
        this.targetModule = targetModule;
        this.targetBusinessObject = targetBusinessObject;
        this.targetBusinessObjectName = targetBusinessObjectName;
        this.status = status;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.companyId = companyId;
    }

}
