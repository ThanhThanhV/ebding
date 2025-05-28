package com.xdp.utils;


import com.xdp.dto.fm.BudgetAvailableDTO;
import com.xdp.dto.fm.BudgetDTO;
import com.xdp.dto.fm.BudgetTransactionDTO;
import com.xdp.dto.fm.BudgetTransactionSyntheticDTO;
import com.xdp.dto.fm.other.BPCTransactionViewDTO;
import org.apache.commons.lang3.ObjectUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.xdp.utils.AppConstants.SYMBOL_SLASH;
import static com.xdp.utils.AppConstants.VALUE_EMPTY;


public class StringUtils extends org.apache.commons.lang3.StringUtils {

    public static String replaceFormula(Map<String, Object> mapper, String temp) {
        return replace(mapper, "(", ")", temp);
    }

    public static String replace(Map<String, Object> mapper, String prefix, String suffix, String temp) {
        for (Map.Entry<String, Object> entry : mapper.entrySet()) {
            if (temp.contains(entry.getKey())) {
                StringBuilder buffer = new StringBuilder();
                if (prefix != null) {
                    buffer.append(prefix);
                }
                buffer.append(entry.getValue());
                if (suffix != null) {
                    buffer.append(suffix);
                }
                temp = temp.replaceAll(entry.getKey(), buffer.toString());
            }
        }
        return temp;
    }

    public static String generateSymbolByQuantity(int quantity, String symbol) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < quantity; i++) {
            sb.append(symbol);
            if (i < quantity - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    public static String buildKey(String fundCode, String fundCenterCode, String commitmentItemCode) {
        List<String> parts = new ArrayList<>();
        parts.add(fundCode);
        parts.add(fundCenterCode);
        parts.add(commitmentItemCode);

        return buildKey(parts);
        /*return String.format("%s/%s/%s",
                Objects.toString(fundCode, StringUtils.EMPTY),
                Objects.toString(fundCenterCode, StringUtils.EMPTY),
                Objects.toString(commitmentItemCode, StringUtils.EMPTY));*/
    }

    public static String buildKey(Long cid, String fundCenterCode, String commitmentItemCode) {
        return String.format("%s/%s/%s",
                Objects.toString(cid, StringUtils.EMPTY),
                Objects.toString(fundCenterCode, StringUtils.EMPTY),
                Objects.toString(commitmentItemCode, StringUtils.EMPTY));
    }

    public static String buildKey(BudgetDTO dto) {
        List<String> parts = new ArrayList<>();
        parts.add(dto.getDurationCode());
        parts.add(dto.getVersionCode());
        parts.add(dto.getPeriodCode());
        parts.add(dto.getPeriodType());

        return buildKey(parts);
    }

    public static String buildKey(BudgetTransactionSyntheticDTO dto) {
        List<String> parts = new ArrayList<>();
        parts.add(dto.getDurationCode());
        parts.add(dto.getVersionCode());
        parts.add(dto.getPeriodCode());
        parts.add(dto.getPeriodType());
        parts.add(dto.getFundCode());
        parts.add(dto.getFundCenterCode());
        parts.add(dto.getCommitmentItemCode());

        return buildKey(parts);
    }

    public static String buildYearKey(BudgetTransactionSyntheticDTO dto) {
        List<String> parts = new ArrayList<>();
        parts.add(dto.getDurationCode());
        parts.add(dto.getVersionCode());
        parts.add(dto.getFundCode());
        parts.add(dto.getFundCenterCode());
        parts.add(dto.getCommitmentItemCode());

        return buildKey(parts);
    }

    public static String buildAddressKey(String fundCode, String fundCenterCode, String commitmentItemCode) {
        List<String> parts = new ArrayList<>();
        parts.add(fundCode);
        parts.add(fundCenterCode);
        parts.add(commitmentItemCode);

        return buildKey(parts);
    }

    public static String buildKey(BudgetTransactionDTO dto) {
        List<String> parts = new ArrayList<>();
        parts.add(dto.getDurationCode());
        parts.add(dto.getVersionCode());
        parts.add(dto.getPeriodCode());
        parts.add(dto.getPeriodType());
        parts.add(dto.getFundCode());
        parts.add(dto.getFundCenterCode());
        parts.add(dto.getCommitmentItemCode());

        return buildKey(parts);
    }

    public static String buildKey(BudgetTransactionDTO dto, String fundCenterCode, String commitmentItemCode) {
        List<String> parts = new ArrayList<>();
        parts.add(dto.getDurationCode());
        parts.add(dto.getVersionCode());
        parts.add(dto.getPeriodCode());
        parts.add(dto.getPeriodType());
        parts.add(fundCenterCode);
        parts.add(commitmentItemCode);

        return buildKey(parts);
    }

    public static String buildYearKey(BudgetTransactionDTO dto) {
        List<String> parts = new ArrayList<>();
        parts.add(dto.getDurationCode());
        parts.add(dto.getVersionCode());
        parts.add(dto.getFundCode());
        parts.add(dto.getFundCenterCode());
        parts.add(dto.getCommitmentItemCode());

        return buildKey(parts);
    }

    public static String buildYearKey(BudgetTransactionDTO dto, String fundCenterCode, String commitmentItemCode) {
        List<String> parts = new ArrayList<>();
        parts.add(dto.getDurationCode());
        parts.add(dto.getVersionCode());
        parts.add(fundCenterCode);
        parts.add(commitmentItemCode);

        return buildKey(parts);
    }

    public static String buildKey(BudgetAvailableDTO dto) {
        List<String> parts = new ArrayList<>();
        parts.add(dto.getDurationCode());
        parts.add(dto.getVersionCode());
        parts.add(dto.getPeriodCode());
        parts.add(dto.getPeriodType());
        parts.add(dto.getFundCode());
        parts.add(dto.getFundCenterCode());
        parts.add(dto.getCommitmentItemCode());

        return String.join(SYMBOL_SLASH, parts.toArray(new String[0]));
    }

    public static String buildYearKey(BudgetAvailableDTO dto) {
        List<String> parts = new ArrayList<>();
        parts.add(dto.getDurationCode());
        parts.add(dto.getVersionCode());
        parts.add(dto.getFundCode());
        parts.add(dto.getFundCenterCode());
        parts.add(dto.getCommitmentItemCode());

        return String.join(SYMBOL_SLASH, parts.toArray(new String[0]));
    }

    public static String buildKey(String durationCode, String versionCode, String periodCode, String periodType) {
        List<String> parts = new ArrayList<>();
        parts.add(durationCode);
        parts.add(versionCode);
        parts.add(periodCode);
        parts.add(periodType);

        return buildKey(parts);
    }

    public static String buildKey(BPCTransactionViewDTO dto) {
        List<String> parts = new ArrayList<>();
        parts.add(dto.getDurationCode());
        parts.add(dto.getVersionCode());
        parts.add(dto.getPeriodCode());
        parts.add(dto.getPeriodType());
        parts.add(dto.getFundCode());
        parts.add(dto.getFundCenterCode());
        parts.add(dto.getCommitmentItemCode());

        return buildKey(parts);
    }

    public static String buildYearKey(BPCTransactionViewDTO dto) {
        List<String> parts = new ArrayList<>();
        parts.add(dto.getDurationCode());
        parts.add(dto.getVersionCode());
        parts.add(dto.getFundCode());
        parts.add(dto.getFundCenterCode());
        parts.add(dto.getCommitmentItemCode());

        return buildKey(parts);
    }

    private static String buildKey(List<String> parts) {
        return String.join(SYMBOL_SLASH, parts.toArray(new String[0]));
    }

    public static String buildKey(String symbol, String... parts) {
        return String.join(symbol, parts);
    }

    public static boolean isSimilar(String searchX1, String searchX2,
                                    String checkX1, String checkX2) {
        return isFieldMatching(searchX1, checkX1) &&
               isFieldMatching(searchX2, checkX2);
    }

    public static boolean isSimilar(String searchX1, String searchX2, String searchX3,
                                    String checkX1, String checkX2, String checkX3) {
        return isFieldMatching(searchX1, checkX1) &&
               isFieldMatching(searchX2, checkX2) &&
               isFieldMatching(searchX3, checkX3);
    }

    public static boolean isFieldMatching(String searchField, String checkField) {
        return ObjectUtils.isEmpty(searchField) ||
               ObjectUtils.isEmpty(checkField) ||
               Objects.equals(searchField, checkField);
    }

    public static String[] splitKey(String key) {
        String[] parts = key.split("/", -1);
        return new String[]{
                parts.length > 0 ? parts[0] : VALUE_EMPTY,
                parts.length > 1 ? parts[1] : VALUE_EMPTY,
                parts.length > 2 ? parts[2] : VALUE_EMPTY,
        };
    }

    public static String[] splitKey(String key, int actualLength) {
        String[] parts = key != null ? key.split("/", -1) : new String[0];
        actualLength = ObjectUtils.isEmpty(actualLength) ? parts.length : actualLength;
        int expectedParts = Math.max(3, actualLength); // lấy lớn nhất giữa thực tế và 3

        String[] result = new String[expectedParts];
        for (int i = 0; i < expectedParts; i++) {
            result[i] = i < actualLength ? parts[i] : VALUE_EMPTY;
        }
        return result;
    }


}
