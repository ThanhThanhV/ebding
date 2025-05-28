package com.xdp.dto.fm.response;

import com.xdp.dto.fm.BudgetTransactionDTO;
import com.xdp.dto.fm.BudgetTransactionSyntheticDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Set;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BudgetTransactionResponse {

    List<BudgetTransactionDTO> validDTOs;
    List<BudgetTransactionDTO> warningDTOs;
    List<BudgetTransactionDTO> errorDTOs;

    Integer countValid;
    Integer countDuplicate;
    Integer countWarning;
    Integer countError;

    List<BudgetTransactionSyntheticDTO> syntheticDTOs;

    Integer countSynthetic;

    boolean ignored;
    boolean isYear;
    Set<String> durationCodes;

}
