package com.xdp.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

/**
 * Danh sách Dự án đã thực hiện với khối bảo hiểm

 * Type: NT bảo hiểm
 * */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectInsuranceDto {
    String id;
    String year;// năm thực hiện dự án
    String customer;// khách hàng
    String projectName;// tên dự án
    String cost;// Giá trị của dự án
    String typeOf;// loại dịch vụ
    String filename;// Thông tin đính kèm
    String attachmentId;// id File đính kèm
}
