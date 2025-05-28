package com.xdp.dto.fm;

import com.xdp.utils.AppConstants;
import com.xdp.utils.StringUtils;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.ObjectUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import static com.xdp.utils.AppConstants.SYMBOL_SLASH;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// So tien cua Kiem soat Ngan sach
public class ControlAmountDTO {

    // So tien
    BigDecimal amount;

    // Key tong hop tu fundCenterCode/commitmentItemCode
    String valueKey;

    // Loai (Tang || Giam)
    String type;

    // Phien ban (Lay tu ben BPC)
    String versionCode;

    // Nam tai chinh (Lay tu ben BPC)
    String durationCode;

    // Ky ngan sach (Lay tu ben BPC)
    String periodCode;

    // Loai ky ngan sach (Lay tu ben BPC)
    String periodType;

    // Trung tam Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> levelCode)
    String fundCenterCode;

    // Khoan muc Ngan sach (Lay cap nho nhat ---> BPC MD Service ---> accountCode)
    String commitmentItemCode;

    public static void buildControlAmountDTO(BudgetTransactionDTO dto, List<ControlAmountDTO> controlAmountDTOs) {
        ControlAmountDTO controlAmountDTO;
        ControlAmountDTO refControlAmountDTO = null;

        if (Objects.equals(AppConstants.BudgetType.new_issuance.getValue(), dto.getOriginType()) ||
            AppConstants.BudgetType.supplementary.getValue().equals(dto.getOriginType())) {
            controlAmountDTO = buildControlAmountDTO(
                    dto, AppConstants.TransferType.increase.getValue(), dto.getAmount()
            );
        } else if (Objects.equals(AppConstants.BudgetType.withdrawal.getValue(), dto.getOriginType())) {
            controlAmountDTO = buildControlAmountDTO(
                    dto, AppConstants.TransferType.diminish.getValue(), dto.getAmount().negate()
            );
        } else if (Objects.equals(AppConstants.BudgetType.transfer.getValue(), dto.getOriginType())) {
            controlAmountDTO = buildControlAmountDTO(
                    dto, AppConstants.TransferType.diminish.getValue(), dto.getAmount().negate()
            );

            String keyRef = StringUtils.buildKey(
                    SYMBOL_SLASH, dto.getDurationCode(), dto.getVersionCode(), dto.getPeriodCode(),
                    dto.getPeriodType(), dto.getRefFundCenterCode(), dto.getRefCommitmentItemCode()
            );
            refControlAmountDTO = buildRefControlAmountDTO(
                    dto, keyRef, AppConstants.TransferType.increase.getValue(), dto.getAmount().abs()
            );
        } else {
            controlAmountDTO = buildControlAmountDTO(
                    dto, AppConstants.TransferType.increase.getValue(), dto.getAmount()
            );
        }

        if (ObjectUtils.isNotEmpty(controlAmountDTO)) controlAmountDTOs.add(controlAmountDTO);
        if (ObjectUtils.isNotEmpty(refControlAmountDTO)) controlAmountDTOs.add(refControlAmountDTO);
    }

    public static ControlAmountDTO buildControlAmountDTO(BudgetTransactionDTO dto, String type, BigDecimal amount) {
        return ControlAmountDTO.builder()
                .valueKey(dto.getValueKey())
                .type(type)
                .durationCode(dto.getDurationCode())
                .versionCode(dto.getVersionCode())
                .periodCode(dto.getPeriodCode())
                .periodType(dto.getPeriodType())
                .fundCenterCode(dto.getFundCenterCode())
                .commitmentItemCode(dto.getCommitmentItemCode())
                .amount(amount)
                .build();
    }

    public static ControlAmountDTO buildRefControlAmountDTO(BudgetTransactionDTO dto, String valueKey, String type, BigDecimal amount) {
        return ControlAmountDTO.builder()
                .valueKey(valueKey)
                .type(type)
                .durationCode(dto.getDurationCode())
                .versionCode(dto.getVersionCode())
                .periodCode(dto.getPeriodCode())
                .periodType(dto.getPeriodType())
                .fundCenterCode(dto.getRefFundCenterCode())
                .commitmentItemCode(dto.getRefCommitmentItemCode())
                .amount(amount)
                .build();
    }

    /*public static ControlAmountDTO buildControlAmountDTO(BudgetTransactionSyntheticDTO dto) {
        return ControlAmountDTO.builder()
                .valueKey(dto.getValueKey())
                .durationCode(dto.getDurationCode())
                .versionCode(dto.getVersionCode())
                .periodCode(dto.getPeriodCode())
                .periodType(dto.getPeriodType())
                .fundCenterCode(dto.getFundCenterCode())
                .commitmentItemCode(dto.getCommitmentItemCode())
                .amount(dto.getAmount())
                .build();
    }*/

}
