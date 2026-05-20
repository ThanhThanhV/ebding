package com.xdp.dto.fm;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xdp.dto.fm.XDPBaseDTO;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Giao dich Ngan sach
public class BudgetTransactionDTO extends XDPBaseDTO {

    Integer index;

    // ID cua Ngan sach kha dung
    Long budgetAvailableId;

    // ID cua Kiem soat ngan sach
    Long toleranceProfileId;

    // Ma
    String code;

    // Loai cua du lieu Goc tu Budget hoac Budget Spending
    String originType;

    // Loai (Tang/Giam)
    String type;

    // Ma nhom, gom nhom co loai la dieu chuyen tu refType la budget
    String groupCode;

    // ID (Lap ngan sach, Tieu dung ngan sach)
    Long refId;

    // Loai (Lap ngan sach, Tieu dung ngan sach)
    String refType;

    // Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> dimensionCode)
    String fundCode;

    // Trung tam Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> levelCode)
    String fundCenterCode;

    // Khoan muc Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> accountCode)
    String commitmentItemCode;

    // Ngan sach lien ket (Lay cap nho nhat ---> BPC MD Service ---> dimensionCode)
    String refFundCode;

    // Trung tam Ngan sach lien ket (Lay cap nho nhat ---> BPC MD Service ---> levelCode)
    String refFundCenterCode;

    // Khoan muc Ngan sach lien ket (Lay cap nho nhat ---> BPC MD Service ---> accountCode)
    String refCommitmentItemCode;

    // Loai giao dich tham chieu
    String transactionType;

    // Loai giao dich tham chieu
    String refTransactionType;

    // Ma chung tu tham chieu
    String refDocumentCode;

    // Ma chung tu
    String documentCode;

    // Phan loai cua Loai giao dich
    String tranType;

    // Cach xu ly cua Loai giao dich
    String tranSolution;

    // Phan loai cua Loai giao dich
    String refTranType;

    // Cach xu ly cua Loai giao dich
    String refTranSolution;

    // Ngay giao dich
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ssZ",
            timezone = "Asia/Ho_Chi_Minh"
    )
    Instant transactionDate;

    // Phien ban (Lay tu ben BPC)
    String versionCode;

    // Nam tai chinh (Lay tu ben BPC)
    String durationCode;

    // Ky ngan sach (Lay tu ben BPC)
    String periodCode;

    // Loai ky ngan sach (Lay tu ben BPC)
    String periodType;

    // So tien
    BigDecimal amount;

    // So tien truoc thue
    BigDecimal amountBeforeTax;

    // Thue suat
    BigDecimal taxRate;

    // Don vi tinh (Lay o Danh muc MD Chung)
    String unit;

    // Trang thai hoan thanh
    String completedStatus;

    // Mo ta
    String description;

    // Hien thi/An hien thi du lieu cha
    Boolean isParent;

    // Key tong hop dia chi ngan sach tu fundCode/fundCenterCode/commitmentItemCode
    String addressKey;

    // Key tong hop tu nam cua fundCenterCode/commitmentItemCode
    String valueYearKey;

    // Key tong hop tu fundCenterCode/commitmentItemCode
    String valueKey;

    // Key tong hop tu nam fundCenterCode/commitmentItemCode
    String valueYearKeyRef;

    // Key tong hop tu fundCenterCode/commitmentItemCode
    String valueKeyRef;

    // Key tong hop
    String syntheticKey;

    // Key tong hop
    String syntheticRefKey;

    // Key an, de nhan biet dong bo he thong khac
    String integrationKey;

    boolean initBudgetAvailable;

    // Thong tin loi
    InfoAmountDTO infoAmountDTO;

    // Truong quy doi tu he thong khac sang
    Map<String, Object> conversionField;

    // Constructor cho BudgetTransactionDTO
    public BudgetTransactionDTO(Long id, String code, String type, String groupCode, Long refId, String refType,
                                String fundCode, String fundCenterCode, String commitmentItemCode,
                                String refFundCode, String refFundCenterCode, String refCommitmentItemCode,
                                String refDocumentCode, String refTransactionType,
                                BigDecimal amount, String unit,
                                Long companyId, Instant createDate, String createBy, Instant modifiedDate,
                                String updateBy, Long version, Integer status) {
        this.id = id;
        this.code = code;
        this.type = type;
        this.groupCode = groupCode;
        this.refId = refId;
        this.refType = refType;
        this.fundCode = fundCode;
        this.fundCenterCode = fundCenterCode;
        this.commitmentItemCode = commitmentItemCode;
        this.refFundCode = refFundCode;
        this.refFundCenterCode = refFundCenterCode;
        this.refCommitmentItemCode = refCommitmentItemCode;
        this.refDocumentCode = refDocumentCode;
        this.refTransactionType = refTransactionType;
        this.amount = amount;
        this.unit = unit;

        setAuditFields(companyId, createDate, createBy, modifiedDate, updateBy, version, status);
    }

    // Constructor cho BudgetTransactionDTO
    public BudgetTransactionDTO(Long id, String code, String type, String groupCode, Long refId, String refType,
                                String fundCode, String fundCenterCode, String commitmentItemCode,
                                String refFundCode, String refFundCenterCode, String refCommitmentItemCode,
                                String refDocumentCode, String refTransactionType,
                                Instant transactionDate, String durationCode, String versionCode,
                                String periodCode, String periodType, BigDecimal amount, String unit,
                                Long companyId, Instant createDate, String createBy, Instant modifiedDate,
                                String updateBy, Long version, Integer status) {
        this.id = id;
        this.code = code;
        this.type = type;
        this.groupCode = groupCode;
        this.refId = refId;
        this.refType = refType;
        this.fundCode = fundCode;
        this.fundCenterCode = fundCenterCode;
        this.commitmentItemCode = commitmentItemCode;
        this.refFundCode = refFundCode;
        this.refFundCenterCode = refFundCenterCode;
        this.refCommitmentItemCode = refCommitmentItemCode;
        this.refDocumentCode = refDocumentCode;
        this.refTransactionType = refTransactionType;
        this.transactionDate = transactionDate;
        this.durationCode = durationCode;
        this.versionCode = versionCode;
        this.periodCode = periodCode;
        this.periodType = periodType;
        this.amount = amount;
        this.unit = unit;

        setAuditFields(companyId, createDate, createBy, modifiedDate, updateBy, version, status);
    }

    // Constructor cho BudgetTransactionDTO voi field cua BudgetDTO
    public BudgetTransactionDTO(Long id, String code, String type, String groupCode, Long refId, String refType,
                                String fundCode, String fundCenterCode, String commitmentItemCode,
                                String refFundCode, String refFundCenterCode, String refCommitmentItemCode,
                                String refDocumentCode, String refTransactionType,
                                String durationCode, String versionCode, String periodCode, String periodType,
                                BigDecimal amount, String unit,
                                Long companyId, Instant createDate, String createBy, Instant modifiedDate,
                                String updateBy, Long version, Integer status) {
        this.id = id;
        this.code = code;
        this.type = type;
        this.groupCode = groupCode;
        this.refId = refId;
        this.refType = refType;
        this.fundCode = fundCode;
        this.fundCenterCode = fundCenterCode;
        this.commitmentItemCode = commitmentItemCode;
        this.refFundCode = refFundCode;
        this.refFundCenterCode = refFundCenterCode;
        this.refCommitmentItemCode = refCommitmentItemCode;
        this.refDocumentCode = refDocumentCode;
        this.refTransactionType = refTransactionType;
        this.durationCode = durationCode;
        this.versionCode = versionCode;
        this.periodCode = periodCode;
        this.periodType = periodType;
        this.amount = amount;
        this.unit = unit;

        setAuditFields(companyId, createDate, createBy, modifiedDate, updateBy, version, status);
    }

    // Constructor cho BudgetTransactionDTO voi field cua BudgetSpendingDTO
    public BudgetTransactionDTO(Long id, String code, String type, String groupCode, Long refId, String refType,
                                String fundCode, String fundCenterCode, String commitmentItemCode,
                                String documentCode, String transactionType, Instant transactionDate,
                                String refDocumentCode, String refTransactionType,
                                String durationCode, String versionCode, String periodCode, String periodType,
                                BigDecimal amount, String unit, String completedStatus,
                                Long companyId, Instant createDate, String createBy, Instant modifiedDate,
                                String updateBy, Long version, Integer status) {
        this.id = id;
        this.code = code;
        this.type = type;
        this.groupCode = groupCode;
        this.refId = refId;
        this.refType = refType;
        this.fundCode = fundCode;
        this.fundCenterCode = fundCenterCode;
        this.commitmentItemCode = commitmentItemCode;
        this.documentCode = documentCode;
        this.transactionType = transactionType;
        this.transactionDate = transactionDate;
        this.refDocumentCode = refDocumentCode;
        this.refTransactionType = refTransactionType;
        this.durationCode = durationCode;
        this.versionCode = versionCode;
        this.periodCode = periodCode;
        this.periodType = periodType;
        this.amount = amount;
        this.unit = unit;
        this.completedStatus = completedStatus;

        setAuditFields(companyId, createDate, createBy, modifiedDate, updateBy, version, status);
    }

    private void setAuditFields(Long companyId, Instant createDate, String createBy,
                                Instant modifiedDate, String updateBy, Long version, Integer status) {
        this.companyId = companyId;
        this.createDate = createDate;
        this.createBy = createBy;
        this.modifiedDate = modifiedDate;
        this.updateBy = updateBy;
        this.version = version;
        this.status = status;
    }

}
