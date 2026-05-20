package com.xdp.dto.fm.request;

import com.xdp.dto.fm.BudgetTransactionDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BudgetTransactionRequest {

    // Phien ban (Lay tu ben BPC)
    String versionCode;

    // Nam tai chinh (Lay tu ben BPC)
    String durationCode;

    // Ky ngan sach (Lay tu ben BPC)
    String periodCode;

    // Loai ky ngan sach (Lay tu ben BPC)
    String periodType;

    Long processInstanceId;

    Long refId;

    String refType;

    String budgetType;

    String documentCode;

    String transactionType;

    Instant transactionDate;

    String completedStatus;

    String lockKey;

    boolean isThrow;

    boolean isSync;

    Integer statusSync;

    String stateSync;

    Set<Long> deleteIds;

    List<BudgetTransactionDTO> budgetTransactionDTOs;

}
