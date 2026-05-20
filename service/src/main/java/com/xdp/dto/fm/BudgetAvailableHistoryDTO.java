/*
package com.xdp.fm.share.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Lich su ghi nhan su thay doi cua Ngan sach Kha dung
public class BudgetAvailableHistoryDTO extends XDPBaseDTO {

    // ID Giao dich cua Ngan sach (Lien ket voi bang BudgetTransaction)
    Long budgetTransactionId;

    // ID Ngan sach Kha dung (Lien ket voi bang BudgetAvailable)
    Long budgetAvailableId;

    // Nguon ngan sach
    String fundCode;

    // Trung tam ngan sach (Lay cap nho nhat)
    String fundCenterCode;

    // Khoan muc ngan sach (Lay cap nho nhat)
    String commitmentItemCode;

    // Ngày giao dịch
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ssZ",
            timezone = "Asia/Ho_Chi_Minh"
    )
    Instant transactionDate;

    // Loai thay doi (Tang/Giam)
    String transactionType;

    // Loai thay doi (budget || budget-spending)
    String entityType;

    // So tien thay doi trong giao dich
    BigDecimal amountChange;

    // So tien kha dung
    BigDecimal amountAvailable;

    // So tien da chi tieu sau thay doi
    BigDecimal amountUsed;

    // So tien con lai sau thay doi
    BigDecimal amountRemain;

    // So tien kha dung truoc thay doi
    BigDecimal previousAmountAvailable;

    // So tien da chi tieu truoc thay doi
    BigDecimal previousAmountUsed;

    // So tien con lai truoc thay doi
    BigDecimal previousAmountRemain;

    // Mô tả giao dịch
    String description;

}
*/
