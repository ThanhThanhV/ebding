package com.xdp.utils.enums;

import lombok.Getter;

/** Trạng thái đồng bộ PO Mua sắm sang PO mua hàng ERP (scm-po). */
@Getter
public enum ErpSyncStateEnum {
    /** Đang gọi scm-po. Giữ chỗ để hai lần đồng bộ chạy cùng lúc không tạo hai PO bên ERP. */
    SYNCING("SYNCING"),
    /** scm-po đã tạo PO mua hàng — {@code erpPoCode} có giá trị. */
    SYNCED("SYNCED"),
    /** Lần gần nhất lỗi — lý do ở {@code erpSyncMessage}, đồng bộ lại bằng tay được. */
    FAILED("FAILED");

    private final String value;

    ErpSyncStateEnum(String value) {
        this.value = value;
    }
}
