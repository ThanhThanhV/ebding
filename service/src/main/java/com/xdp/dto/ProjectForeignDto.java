package com.xdp.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

/**
 * Danh sách Dự án xuất khẩu đã thực hiện trong 3 năm gần nhất ( loai: NT Nước ngoài)
 * */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectForeignDto {
    String id;
    String year;// năm thực hiện dự án
    String customer; //Khách hàng dự án
    String nation;// Quốc gia
    Boolean isG7;//Quốc gia có thuộc G7 không
    String projectName;//Tên dự án
    String cost;//GIá trị của dự án
    String typeOf;//Loại hàng hoá dịch vụ
    String filename;// Thông tin đính kèm
    String attachmentId;// id File đính kèm
}
