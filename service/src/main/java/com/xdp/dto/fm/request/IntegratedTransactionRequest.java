package com.xdp.dto.fm.request;

import com.xdp.dto.fm.BudgetTransactionDTO;
import com.xdp.dto.fm.IntegrationConfigDTO;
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
public class IntegratedTransactionRequest {

    // Ky hieu (*) danh cho ben tich hop can phai quan tam va co

    Long id;

    // Ma
    String code;

    // (*) Ma - Nghiep vu ben tich hop (Co the la DocumentCode luon)
    String systemCode;

    // (*) Ten - Nghiep vu ben tich hop
    String name;

    // (*) Loai - Nghiep vu ben tich hop
    String type;

    // ID Ban ghi Nghiep vu ben He thong khac day sang
    Long refId;

    // RefType mac dinh la budget_spending
    String refType;

    // (*) Nguon ung dung - Nghiep vu ben tich hop
    String source;

    // (*) Ma tham chieu - Nghiep vu ben tich hop
    String documentCode;

    // (*) Loai giao dich - Nghiep vu ben tich hop
    String transactionType;

    // (*) Ngay giao dich - Nghiep vu ben tich hop
    Instant transactionDate;;

    // Phien ban (Lay tu ben BPC)
    String versionCode;

    // Nam tai chinh (Lay tu ben BPC)
    String durationCode;

    // Ky ngan sach (Lay tu ben BPC)
    String periodCode;

    // Loai ky ngan sach (Lay tu ben BPC)
    String periodType;

    // (*) Nguoi chiu trach nhiem - Nghiep vu ben tich hop (Mac dinh uid neu khong truyen gi)
    String responsibleId;

    // Trang thai hoan thanh
    String completedStatus;

    // (*) Mo ta - Nghiep vu ben tich hop
    String description;

    // (*) Trang thai - Nghiep vu ben tich hop
    Integer status;

    // Trang thai
    String state;

    // Che do loi: Dung luon hoac tra ra Danh sach loi
    boolean isThrow;

    boolean isSync;

    Integer statusSync;

    String stateSync;

    // Truyen danh sach IDs cua Giao dich de xoa
    Set<Long> deleteIds;

    // Cau hinh tich hop Quy doi
    List<IntegrationConfigDTO> integrationConfigDTOs;

    // Danh sach Giao dich Ngan sach
    List<BudgetTransactionDTO> budgetTransactionDTOs;

}
