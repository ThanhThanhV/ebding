package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
/**
 * Thông tin khác
 * */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class OtherInformationDto {
    String type;// Mục
    String note;// GHi chú
    String filename;// Tài liệu đính kèm
    String attachmentId;// Tài liệu đính kèm
}
