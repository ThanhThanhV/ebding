package com.xdp.dto.fm;

import com.xdp.dto.fm.request.BudgetTransactionRequest;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Lap ngan sach
public class BudgetDTO extends XDPBaseDTO {

    String code;

    String name;

    // Loai: Cap moi, Bo sung, Thu hoi, Dieu chuyen...
    String type;

    // Nguon: (FM, EHS, ERP, HCM...)
    String source;

    // Nam tai chinh (Lay tu ben BPC)
    String durationCode;

    // Phien ban (Lay tu ben BPC)
    String versionCode;

    // Ten phien ban (Lay tu ben BPC)
    String versionName;

    // Ky ngan sach (Lay tu ben BPC)
    String periodCode;

    // Loai ky ngan sach (Lay tu ben BPC)
    String periodType;

    // Ten ky ngan sach (Lay tu ben BPC)
    String periodName;

    // Co phai la dang phat hanh phien ban
    Boolean checkRelease;

    // Mo ta
    String description;

    // Nguoi phu trach
    String responsibleId;

    Long processInstanceId;

    String state;

    BudgetTransactionRequest transactionRequest;

    public BudgetDTO(Long id, String code, String name, String type, String source, String durationCode, String versionCode,
                     String periodCode, String periodType, Boolean checkRelease, Long companyId,
                     Instant createDate, String createBy, Instant modifiedDate, String updateBy, Long version, Integer status) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.type = type;
        this.source = source;
        this.durationCode = durationCode;
        this.versionCode = versionCode;
        this.periodCode = periodCode;
        this.periodType = periodType;
        this.checkRelease = checkRelease;
        this.companyId = companyId;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.status = status;
    }

}
