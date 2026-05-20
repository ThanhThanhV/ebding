package com.xdp.dto.fm;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xdp.dto.fm.request.BudgetTransactionRequest;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Tieu dung Ngan sach
public class BudgetSpendingDTO extends XDPBaseDTO {

    String code;

    String name;

    // Nguon: (FM, EHS, ERP, HCM...)
    String source;

    // Ma chung tu
    String documentCode;

    // Loai giao dich
    String transactionType;

    // Ngay giao dich
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ssZ",
            timezone = "Asia/Ho_Chi_Minh"
    )
    Instant transactionDate;

    // Nam tai chinh (Lay tu ben BPC)
    String durationCode;

    // Phien ban (Lay tu ben BPC)
    String versionCode;

    // Ky ngan sach (Lay tu ben BPC)
    String periodCode;

    // Loai ky ngan sach (Lay tu ben BPC)
    String periodType;

    // Trang thai hoan thanh
    String completedStatus;

    // Mo ta
    String description;

    // Nguoi phu trach
    String responsibleId;

    Long processInstanceId;

    String state;

    BudgetTransactionRequest transactionRequest;

    public BudgetSpendingDTO(Long id, String code, String name, String source, String documentCode,
                             String durationCode, String versionCode, String periodCode, String periodType,
                             String transactionType, Instant transactionDate, String completedStatus, String description,
                             String responsibleId, Long processInstanceId, String state,
                             Long companyId, Instant createDate, String createBy,
                             Instant modifiedDate, String updateBy,
                             Long version, Integer status) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.source = source;
        this.documentCode = documentCode;
        this.durationCode = durationCode;
        this.versionCode = versionCode;
        this.periodCode = periodCode;
        this.periodType = periodType;
        this.transactionType = transactionType;
        this.transactionDate = transactionDate;
        this.completedStatus = completedStatus;
        this.description = description;
        this.responsibleId = responsibleId;
        this.processInstanceId = processInstanceId;
        this.state = state;
        this.companyId = companyId;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.status = status;
    }

}
