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
// Bang Mapping ky ngan sach BPC MD
public class DurationPeriodMappingDTO extends XDPBaseDTO {

    // Nam tai chinh (Lay tu ben BPC)
    String durationCode;

    // Loai ky ngan sach (Thang/Quy/Nam) || (year/quarter/month)
    String type;

    // ID Lien ket (ID cua nam ngan sach lay ben bpc_md_service.duration_period)
    Long refId;

    public DurationPeriodMappingDTO(Long id, String type, Long refId,
                                    Long companyId, Instant createDate, String createBy,
                                    Instant modifiedDate, String updateBy, Long version, Integer status
    ) {
        this.id = id;
        this.type = type;
        this.refId = refId;
        this.companyId = companyId;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.status = status;
    }

}
