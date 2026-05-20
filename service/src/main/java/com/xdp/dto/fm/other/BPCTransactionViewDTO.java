package com.xdp.dto.fm.other;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xdp.dto.fm.XDPBaseDTO;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.ObjectUtils;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BPCTransactionViewDTO extends XDPBaseDTO {

    // Ngay chuyen doi
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ssZ",
            timezone = "Asia/Ho_Chi_Minh"
    )
    Instant exchangeDate;

    // Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> dimensionCode)
    String fundCode;

    // Trung tam Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> levelCode)
    String fundCenterCode;

    // Khoan muc Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> accountCode)
    String commitmentItemCode;

    // Dong tien co so -> Uu tien truoc so voi amount
    BigDecimal amountBase;

    // Don vi co so -> Uu tien truoc so voi unit
    String unitBase;

    // So tien
    BigDecimal amount;

    // Don vi tinh
    String unit;

    // Nam tai chinh
    String durationCode;

    // Phien ban
    String versionCode;

    // Ky ngan sach
    String periodCode;

    // Loai ngan sach
    String periodType;

    // Trang thai ban hanh
    boolean releaseStatus;

    boolean hasChildAccount;

    boolean hasChildLevel;

    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ssZ",
            timezone = "Asia/Ho_Chi_Minh"
    )
    Instant fromDate;

    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ssZ",
            timezone = "Asia/Ho_Chi_Minh"
    )
    Instant toDate;

    public static BPCTransactionViewDTO fromResultSet(ResultSet rs) throws SQLException {
        return BPCTransactionViewDTO.builder()
                .exchangeDate(
                        rs.getTimestamp("exchange_date") != null
                                ? rs.getTimestamp("exchange_date").toInstant()
                                : null
                )
                .fundCode(rs.getString("fund_code"))
                .fundCenterCode(rs.getString("fund_center_code"))
                .commitmentItemCode(rs.getString("commitment_item_code"))
                .amountBase(getBigDecimalOrDefault(rs, "amount_base"))
                .unitBase(rs.getString("unit_base"))
                .amount(getBigDecimalOrDefault(rs, "amount"))
                .unit(rs.getString("unit"))
                .durationCode(rs.getString("duration_code"))
                .versionCode(rs.getString("version_code"))
                .periodCode(rs.getString("period_code"))
                .periodType(rs.getString("period_type"))
                .releaseStatus(getBooleanOrDefault(rs, "release_status"))
                .hasChildAccount(getBooleanOrDefault(rs, "has_child_account"))
                .hasChildLevel(getBooleanOrDefault(rs, "has_child_level"))
                .build();
    }

    private static BigDecimal getBigDecimalOrDefault(ResultSet rs, String columnName) throws SQLException {
        String value = rs.getString(columnName);
        if (ObjectUtils.isEmpty(value)) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private static boolean getBooleanOrDefault(ResultSet rs, String columnName) throws SQLException {
        return ObjectUtils.isNotEmpty(rs.getObject(columnName)) && rs.getBoolean(columnName);
    }

}

