package com.xdp.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CertificateDto {
    String type;//Loại chứng chỉ
    String number;//Mã chứng chỉ
    String rank;// Hạng
    String note;
    String filename; //Tên file tài liệu
    String attachmentId; // ID file tai lieu
}
