package com.xdp.service.erp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Giá trị đầu PO bên ERP mà PO Mua sắm không có: loại chứng từ, tổ chức / nhóm mua hàng...
 *
 * <p>Đọc từ {@code nspace.erp-po.*}. {@code type}, {@code purOrgId}, {@code purGroupId}, {@code toleranceType}, {@code orgId} scm-po bắt buộc: thiếu thì
 * không gửi và ghi rõ khoá cấu hình vào {@code erpSyncMessage}. Các trường còn lại để trống thì không gửi.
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
    /** Loại dung sai nhận hàng: {@code limited} hoặc {@code unlimited}. */
    private String toleranceType;
    private BigDecimal toleranceRate;
    /** Đơn vị yêu cầu của dòng hàng ("Requested unit" bên scm-po). */
    private Long orgId;
}
