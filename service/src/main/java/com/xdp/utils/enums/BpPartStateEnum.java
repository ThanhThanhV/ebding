package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BpPartStateEnum {
    INVITE_NEGOTIATE, // mời đàm phán
    BUDGET_ADJUSTMENT, // điều chỉnh dự toán
    CANCEL, // hủy
    INVITE_RE_OFFER, // mời chào lại giá
    RE_OFFER, // chào lại giá
    DEADLINE_RE_OFFER, // hết hạn chào lại giá
    OPEN_RE_OFFER_DOC, // mở hồ sơ chào lại giá
    REVIEW_RE_OFFER_DOC, // dánh giá hồ sơ chào lại giá
    COMPLETE_RE_OFFER_DOC, // hoàn thành đánh giá
    VENDOR_SELECTION_COMPLETE, // hoàn thành lựa chọn nhà thầu
    CANCEL_RE_BIDDING; // hủy - đấu thầu lại

}
