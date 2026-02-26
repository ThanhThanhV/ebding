package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;
import org.springframework.context.MessageSource;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
public enum BiddingTypeEnum {
    DOMESTIC_OPEN_BIDDING("Đấu thầu rộng rãi"),
    APPOINTING_DOMESTIC_CONTRACTOR("Chỉ định thầu thông thường"),
    DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER("Chào hàng cạnh tranh rút gọn"),
    PRIVATE_QUOTATION("Mua sắm nhỏ lẻ"),
    SHORT_TENDER("Chỉ định thầu rút gọn"),
    DIRECT_PURCHASE("Mua sắm trực tiếp"),
    JOINT_VENTURE("Liên doanh"),
    FRAMEWORK_AGREEMENT("Hợp đồng nguyên tắc"),
    PRE_BID_AGREEMENT("Thoả thuận trước đấu thầu"),
    SIMILAR_SUPPLY_WITHIN_6_MONTHS("Cung cấp hàng hoá tương tự trong 6 tháng"),
    INVITE_THREE_SUPPLIERS("Mời 3 nhà cung cấp"),
    INVITE_ONE_SUPPLIER_UNDER_100M_OR_DIRECT_NEGOTIATION("Mời 1 NCC chào giá dưới 100tr hoặc đàm phán trực tiếp"),
    COMPETITIVE_OFFER("Chào hàng cạnh tranh thông thường");

    private final String value;

    BiddingTypeEnum(String value) {
        this.value = value;
    }

    public static Stream<BiddingTypeEnum> stream() {
        return Stream.of(BiddingTypeEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for (BiddingTypeEnum s : values()) {
            res.put(s.name(), s.getValue());
        }
        return res;
    }

    public static String getDisplayValcueByCode(String code) {
        try {
            BiddingTypeEnum biddingTypeEnum = BiddingTypeEnum.valueOf(code);
            return biddingTypeEnum.getValue();
        } catch (IllegalArgumentException e) {
            return code; // Trả về code gốc nếu không tìm thấy enum
        }
    }

    public static List<String> negoOrPurchaseDirect() {
        return Stream.of(BiddingTypeEnum.values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }
}
