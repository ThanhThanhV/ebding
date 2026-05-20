package com.xdp.dto.fm;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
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
// Tong hop Giao dich Ngan sach
public class BudgetTransactionSyntheticDTO extends XDPBaseDTO {

    // ID cua Kiem soat Ngan sach
    Long toleranceProfileId;

    // ID cua Ngan sach Kha dung
    Long budgetAvailableId;

    // Phan loai (Lay o Danh muc fm.service.transaction_type)
    String tranType;

    // Cach xu ly (Lay o Danh muc fm.service.transaction_type)
    String tranSolution;

    // Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> dimensionCode)
    String fundCode;

    // Trung tam Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> levelCode)
    String fundCenterCode;

    // Khoan muc Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> accountCode)
    String commitmentItemCode;

    // Loai giao dich
    String transactionType;

    // Ngay giao dich giao dich
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ssZ",
            timezone = "Asia/Ho_Chi_Minh"
    )
    Instant transactionDate;

    // Ma tham chieu
    String documentCode;

    // So tien
    BigDecimal amount;

    // So tien tham chieu
    BigDecimal amountRef;

    // So tien chenh lech
    BigDecimal amountDifference;

    // So tien giu lai
    BigDecimal amountRetained;

    // Trang thai Hoan thanh
    String completedStatus;

    // Co moi quan he cap duoi khong
    boolean hasRef;

    // Key tong hop Dia chi Ngan sach
    String addressKey;

    // Key tong hop
    String syntheticKey;

    // Key tong hop
    String syntheticRefKey;

    // Key value
    String valueKey;

    // Mo ta
    String description;

    // Don vi tinh (Lay o Danh muc MD Chung)
    String unit;

    // Nam tai chinh (Lay tu ben BPC)
    String durationCode;

    // Phien ban (Lay tu ben BPC)
    String versionCode;

    // Ky ngan sach (Lay tu ben BPC)
    String periodCode;

    // Loai ky ngan sach (Lay tu ben BPC)
    String periodType;

    // Danh sach cac con
    List<String> keyChildSynthetics;

    public BudgetTransactionSyntheticDTO(Long id, String tranType, String tranSolution,
                                         String fundCode, String fundCenterCode, String commitmentItemCode,
                                         String transactionType, Instant transactionDate, String documentCode,
                                         BigDecimal amount, BigDecimal amountRef, BigDecimal amountDifference,
                                         BigDecimal amountRetained, boolean hasRef, String completedStatus,
                                         String durationCode, String versionCode, String periodCode, String periodType,
                                         Long companyId, Instant createDate, String createBy, Instant modifiedDate,
                                         String updateBy, Long version, Integer status) {
        this.id = id;
        this.tranType = tranType;
        this.tranSolution = tranSolution;
        this.fundCode = fundCode;
        this.fundCenterCode = fundCenterCode;
        this.commitmentItemCode = commitmentItemCode;
        this.transactionType = transactionType;
        this.transactionDate = transactionDate;
        this.documentCode = documentCode;
        this.amount = amount;
        this.amountRef = amountRef;
        this.amountDifference = amountDifference;
        this.amountRetained = amountRetained;
        this.hasRef = hasRef;
        this.completedStatus = completedStatus;
        this.durationCode = durationCode;
        this.versionCode = versionCode;
        this.periodCode = periodCode;
        this.periodType = periodType;
        this.companyId = companyId;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.status = status;
    }

}
