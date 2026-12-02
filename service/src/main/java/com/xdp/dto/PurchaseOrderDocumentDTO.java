package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Data
@SuperBuilder
@NoArgsConstructor
//@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseOrderDocumentDTO {

    private String attachmentId;
    private String attachmentName;
    private String attachmentState;
    private String attachmentType;

    /** Tên màn hình nguồn của tài liệu, dùng hiển thị ở bảng "Tài liệu tham chiếu". */
    private String screen;
    /** Mã loại tài liệu (DocumentTypeEnum). */
    private String type;
    /** Tên loại tài liệu đã dịch theo locale request. */
    private String typeName;
    private String updateBy;
    private Instant createDate;
}
