package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

/**
 * Tài liệu của bước trước được tham chiếu sang bản ghi hiện tại (ORG-TASK-001678).
 * Chỉ đọc: không tạo bản ghi document mới, trỏ thẳng tới file của bản ghi nguồn.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReferenceDocumentDTO {

    private String id;
    /** Tên file gốc. */
    private String name;
    /** Tên hiển thị của tài liệu (rỗng thì lấy tên file gốc). */
    private String titleName;
    /** Tên màn hình nguồn, hiển thị ở cột "Màn hình". */
    private String screen;
    /** Mã loại tài liệu (DocumentTypeEnum). */
    private String type;
    /** Tên loại tài liệu đã dịch theo locale request. */
    private String typeName;
    private String updateBy;
    private Instant createDate;
    /** Id file trên storage sau khi tải về từ eOffice (có thể null với file tự đính kèm). */
    private String approvalFileId;
    /** Id file trên storage của file tự đính kèm. */
    private String notes;
    /** Id file dùng để mở/tải: approvalFileId nếu có, không thì notes. */
    private String lastFileId;
}
