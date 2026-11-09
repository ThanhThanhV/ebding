package com.xdp.service.erp;

import com.xdp.scm_po.sdk.dto.PoHeaderDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * Đầu PO gửi sang scm-po, thêm ba trường ngày mà {@code /po-header/create} bắt buộc nhưng
 * {@link PoHeaderDTO} của scm-po-sdk 4.0.19 (bản mới nhất) chưa khai báo. Khi SDK có các trường này thì bỏ lớp này.
 *
 * <p>Để kiểu chuỗi ISO-8601 thay vì {@code Instant}: đúng dạng đã thử với {@code /po-header/validate} trên beta, và
 * không phụ thuộc cấu hình Jackson của {@code RestClient} trong SDK.
 */
@Getter
@Setter
public class ErpPoHeaderRequest extends PoHeaderDTO {
    /** "Ngày thực hiện đơn mua hàng". */
    private String orderDate;
    /** "Ngày yêu cầu đặt hàng". */
    private String orderRequestDate;
    /** "Ngày giao hàng". */
    private String deliveryDate;
}
