package com.xdp.dto.fm;

import com.xdp.dto.fm.XDPBaseDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.ObjectUtils;

import java.math.BigDecimal;
import java.time.Instant;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Ngan sach Kha dung
public class BudgetAvailableDTO extends XDPBaseDTO {

    // Nam tai chinh (Lay tu ben BPC)
    String durationCode;

    // Phien ban (Lay tu ben BPC)
    String versionCode;

    // Ky ngan sach (Lay tu ben BPC)
    String periodCode;

    // Loai ky ngan sach (Lay tu ben BPC)
    String periodType;

    // Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> dimensionCode)
    String fundCode;

    // Trung tam Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> levelCode)
    String fundCenterCode;

    // Khoan muc Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> accountCode)
    String commitmentItemCode;

    // So tien Ngan sach da cap
    BigDecimal amountAllocated;

    // So tien Ngan sach tieu dung Cam ket
    BigDecimal amountUsedCommitment;

    // So tien Ngan sach tieu dung Thuc te
    BigDecimal amountUsedReality;

    // So tien Ngan sach tieu dung (Cam ket + Thuc te)
    BigDecimal amountUsed;

    // So tien Ngan sach kha dung
    BigDecimal amountRemain;

    // Don vi tinh (Lay o Danh muc MD Chung)
    String unit;

    // Mo ta
    String description;

    public BudgetAvailableDTO(Long id, String durationCode, String versionCode, String periodCode, String periodType,
                              String fundCode, String fundCenterCode, String commitmentItemCode, BigDecimal amountAllocated,
                              BigDecimal amountUsedCommitment, BigDecimal amountUsedReality,
                              BigDecimal amountUsed, BigDecimal amountRemain, String unit, String description,
                              Long companyId, Instant createDate, String createBy, Instant modifiedDate, String updateBy, Long version, Integer status) {
        this.id = id;
        this.durationCode = durationCode;
        this.versionCode = versionCode;
        this.periodCode = periodCode;
        this.periodType = periodType;
        this.fundCode = fundCode;
        this.fundCenterCode = fundCenterCode;
        this.commitmentItemCode = commitmentItemCode;
        this.amountAllocated = amountAllocated;
        this.amountUsedCommitment = amountUsedCommitment;
        this.amountUsedReality = amountUsedReality;
        this.amountUsed = amountUsed;
        this.amountRemain = amountRemain;
        this.unit = unit;
        this.description = description;
        this.companyId = companyId;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.status = status;
        this.isNew = ObjectUtils.isEmpty(id);
    }

}
