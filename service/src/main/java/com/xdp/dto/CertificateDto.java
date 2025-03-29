package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CertificateDto {
    String id;
    Integer type;//Loại chứng chỉ:
    //Nếu type = khác thì sẽ cho nhập thông tin từ input
    String typeValue;// -> Giá trị nhập từ input
    String number;//Mã chứng chỉ
    String rank;// Hạng
    String note;
    String filename; //Tên file tài liệu
    String attachmentId; // ID file tai lieu
}
