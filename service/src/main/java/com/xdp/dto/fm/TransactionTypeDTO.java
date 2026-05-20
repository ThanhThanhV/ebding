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
// Danh mục: Loai giao dich
public class TransactionTypeDTO extends XDPBaseDTO {

    String code;

    String name;

    // Phan loai: (commitment: Cam ket, reality: Thuc te)
    String type;

    // Cach xu ly: (keep: Giu lai, refund: Hoan tra)
    String solution;

    String description;

    public TransactionTypeDTO(Long id, String code, String name, String type, String solution,
                              Long companyId, Instant createDate, String createBy, Instant modifiedDate,
                              String updateBy, Long version, Integer status) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.type = type;
        this.solution = solution;
        this.companyId = companyId;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.status = status;
    }

}