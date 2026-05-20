package com.xdp.dto.fm;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Thiet lap: Kiem soat Ngan sach
public class ToleranceProfileDTO extends XDPBaseDTO {

    // Loai (default_system, custom)
    String type;

    // Key tong hop tu fundCenterCode/commitmentItemCode
    String valueKey;

    // Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> dimensionCode)
    String fundCode;

    // Trung tam Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> levelCode)
    String fundCenterCode;

    // Khoan muc Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> accountCode)
    String commitmentItemCode;

    // Loai phuong thuc kiem soat (Ty le, So tien)
    String methodType;

    // Han muc ngan sach
    BigDecimal budgetLimit;

    // Hanh dong kiem soat (block, warning, not_action)
    String controlAction;

    String description;

    Integer index;

    List<MessageBaseDTO> messages;

    public ToleranceProfileDTO(Long id, String type, String valueKey,
                               String fundCode, String fundCenterCode, String commitmentItemCode,
                               String methodType, BigDecimal budgetLimit, String controlAction, String description,
                               Instant createDate, String createBy, Instant modifiedDate, String updateBy,
                               Long version, Long companyId, Integer status) {
        this.id = id;
        this.type = type;
        this.valueKey = valueKey;
        this.fundCode = fundCode;
        this.fundCenterCode = fundCenterCode;
        this.commitmentItemCode = commitmentItemCode;
        this.methodType = methodType;
        this.budgetLimit = budgetLimit;
        this.controlAction = controlAction;
        this.description = description;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.companyId = companyId;
        this.status = status;
    }

}
