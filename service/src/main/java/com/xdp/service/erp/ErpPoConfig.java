package com.xdp.service.erp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Giá trị đầu PO bên ERP mà PO Mua sắm không có: loại chứng từ, tổ chức / nhóm mua hàng...
 *
 * <p>Đọc từ {@code nspace.erp-po.*}, để trống thì không gửi — scm-po tự áp mặc định hoặc báo lỗi qua
 * {@code /po-header/validate}, lỗi đó được lưu vào {@code erpSyncMessage} để người dùng thấy.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpPoConfig {
    private String type;
    private String transType;
    private String purchaseType;
    private Long purOrgId;
    private Long purGroupId;
    private String orderStatus;
}
