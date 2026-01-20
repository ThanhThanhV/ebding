package com.xdp.utils.enums;

public enum BidPackageStateEnum {
    NEW("NEW", "Gói mua sắm mới"),
    VENDOR_SELECTION_PLANNING("VENDOR_SELECTION_PLANNING", "Kế hoạch LCNT"),
    VENDOR_SELECTED("VENDOR_SELECTED", "Hoàn thành LCNT"),
    CONTRACT("CONTRACT", "Hợp đồng mua sắm"),
    PURCHASE_ORDER("PURCHASE_ORDER", "Đặt hàng mua sắm"),
    VENDOR_SELECTION_PLANNING_APPRAISAL("VENDOR_SELECTION_PLANNING_APPRAISAL","Thẩm định Kế hoạch LCNT"),
    VENDOR_SELECTION_RESULT_APPRAISAL("VENDOR_SELECTION_RESULT_APPRAISAL","Thẩm định Kết quả LCNT"),
    VENDOR_SELECTION_NEGOTIATION("VENDOR_SELECTION_NEGOTIATION","Đàm phán LCNT"),
    VENDOR_SELECTION_RESULT("VENDOR_SELECTION_RESULT","Kết quả LCNT"),
    RFP_DOCUMENT("RFP_DOCUMENT", "Khởi tạo HSMT"),
    BIDDING("BIDDING","Đấu thầu"),
    BID_CLOSE("BID_CLOSE","Đóng thầu"),
    RFP_DOCUMENT_APPRAISAL("RFP_DOCUMENT_APPRAISAL","Thẩm định HSMT"),
    BID_OPEN_EVALUATION("BID_OPEN_EVALUATION","Mở và đánh giá HSDT"),
    PURCHASED("PURCHASED", "Hoàn thành mua sắm");
    private final String code;
    private final String description;

    BidPackageStateEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    // Phương thức tìm enum theo code
    public static BidPackageStateEnum fromCode(String code) {
        for (BidPackageStateEnum state : com.xdp.utils.enums.BidPackageStateEnum.values()) {
            if (state.getCode().equals(code)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Invalid BidPackageState code: " + code);
    }

    // Phương thức kiểm tra trạng thái có hợp lệ không
    public static boolean isValidCode(String code) {
        for (BidPackageStateEnum state : com.xdp.utils.enums.BidPackageStateEnum.values()) {
            if (state.getCode().equals(code)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return code + " - " + description;
    }
}
