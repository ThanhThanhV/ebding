package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

/**
 * Năng lực kĩ thuật: Danh sách máy móc thiết bị cung câp
 * Với type: thi công
 * */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentDto {
    String id;
    String name; // tên may' moc'
    String quantity;// Số lượng
    String unit;// đính kèm
    String filename;//Tên file tài liệu đính kèm
    String attachmentId;// Id file tài liệu đính kèm
}
