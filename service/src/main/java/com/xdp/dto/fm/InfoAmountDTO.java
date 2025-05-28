package com.xdp.dto.fm;

import com.xdp.utils.AppConstants;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Thong tin so tien cua Giao dich
public class InfoAmountDTO {

    int index;

    String refType;

    // Ngan sach Da cap
    BigDecimal amountAllocated;

    // Han muc ngan sach %
    BigDecimal budgetLimit;

    // Ty le %
    BigDecimal discountPercentage;

    // Ngan sach han muc toi da (amountAllocated * budgetLimit %)
    BigDecimal amountMaximumLimit;

    // Tong so tien hien co trong DB
    BigDecimal totalAmountUsedDB;

    // Ngan sach Dang thuc hien giao dich (Da duoc tinh tong tu BudgetTransaction neu co cac cap dia chi giong nhau)
    BigDecimal amountInput;

    // Ngan sach Dang thuc hien giao dich cu trong DB
    BigDecimal amountInputCurrentInDB;

    // Ngan sach Da su dung (Tong theo cot giu lai cua BudgetTransactionSynthetic theo cap valueKey)
    BigDecimal totalAmountUsed;

    // Ngan sach Da su dung Con lai
    BigDecimal totalAmountUsedRemain;

    // Ngan sach giu lai cua du lieu Ref (Lay thong qua thang refDocumentCode)
    BigDecimal amountRetainRef;

    // Ngan sach tieu dung giai phong
    // - Neu solution la Hoan tra (refund) ---> Lay luon giu lieu amountRetainPrev
    // - Neu solution la Giu lai (keep) ---> So sanh cach sau
    // + Neu Ngan sach dang thuc hien amountInput >= Ngan sach giu lai cua thang truoc amountRetainPrev ---> Lay amountRetainPrev
    // + Neu Ngan sach dang thuc hien amountInput < Ngan sach giu lai cua thang truoc amountRetainPrev ---> Lay amountInput
    BigDecimal amountRelease;

    // Ngan sach su dung thuc hien giao dich: (totalAmountUsedRemain - amountInputCurrent - amountRelease + amountInput)
    BigDecimal amountUsedNew;

    // So tien bi vuot (amountUsedNew - amountMaximumLimit) < 0 ---> Da bi vuot
    BigDecimal amountExceeded;

    // % Vuot ngan sach
    BigDecimal percentageExceeded;

    // Phuong thuc giao dich (Ty le, so tien)
    AppConstants.MethodType methodType;

    // Hanh dong kiem soat (Chan giao dich, Canh bao vuot ngan sach)
    AppConstants.ControlActionType controlAction;

    // Thong bao loi
    List<MessageBaseDTO> messages;

}
