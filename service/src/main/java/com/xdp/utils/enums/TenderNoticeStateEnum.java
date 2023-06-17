package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum TenderNoticeStateEnum {
    //    xóa
    INACTIVE(0),
    //    tạo mới
    ACTIVE(1),
    //    Đã đăng tải  => mời thầu
    COMPLETED(2),
    RESERVE(3),
    //    hủy
    CANCEL(4),
    //    nháp
    DRAFT(5),
    //    Đang mời thầu
    INVITATION_BIDDING(6),
    //    Đóng thầu
    CLOSE_BIDDING(7),
    //    Đang Gia hạn
    EXTEND(8),
    //    Đã chọn được nhà thầu
    VENDOR_SELECTION_COMPLETE(10),
    //    Đang xét thầu
    CONTRACTOR_EVALUATION(11);

    private final int value;

    TenderNoticeStateEnum(Integer value){
        this.value = value;
    }
}
