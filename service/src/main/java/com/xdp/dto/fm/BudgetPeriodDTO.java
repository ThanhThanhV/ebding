package com.xdp.dto.fm;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Thiet lap: Ky ngan sach
public class BudgetPeriodDTO extends XDPBaseDTO {

    // Ma ky ngan sach
    String code;

    // Ten ky ngan sach
    String name;

    // Loai ky ngan sach (Thang/Quy/Nam) || (year/quarter/month)
    String type;

    // ID Lien ket (ID cua nam ngan sach lay ben bpc_md_service.duration_period)
    Long refId;

    // Ngay goc
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ssZ",
            timezone = "Asia/Ho_Chi_Minh"
    )
    Date cycleDate;

    // Tu ngay
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ssZ",
            timezone = "Asia/Ho_Chi_Minh"
    )
    Date startDate;

    // Den ngay
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ssZ",
            timezone = "Asia/Ho_Chi_Minh"
    )
    Date endDate;

    // Dong/Mo ky
    boolean isClosed;

    public BudgetPeriodDTO(Long id, String name, String type, Long refId, Date cycleDate,
                           Date startDate, Date endDate, boolean isClosed,
                           Long companyId, Date createDate, String createBy,
                           Date modifiedDate, String updateBy, Long version, Integer status
    ) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.refId = refId;
        this.cycleDate = cycleDate;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isClosed = isClosed;
        this.companyId = companyId;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.status = status;
    }

}
