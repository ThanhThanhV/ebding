package com.xdp.dto.fm.response;

import com.xdp.dto.fm.BudgetSpendingDTO;
import com.xdp.dto.fm.BudgetTransactionDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IntegratedTransactionResponse {

    // Tieu dung Ngan sach
    BudgetSpendingDTO budgetSpendingDTO;

    // Thong tin Giao dich chi tiet
    List<BudgetTransactionDTO> budgetTransactionDTOs;

}
