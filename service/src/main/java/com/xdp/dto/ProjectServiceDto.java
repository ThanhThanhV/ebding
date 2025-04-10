package com.xdp.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

/**
 * Danh sách Dự án đã thực hiện với khối dịch vụ.
 * <p>
 * Type: PRO HH-DV Phục vụ dự án và PRO ĐVVH
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectServiceDto {
    String id;
    String year;// năm thực hiện dự án
    String customer;// khách hàng
    String projectName;// tên dự án
    String cost;// Giá trị của dự án
    String itemId; // Loại hàng hoá dịch vụ
    String filename;//tài liệu đính kèm
    String rank; //Xếp hang  dư án
    String attachmentId;// id File đính kèm
    Integer projectType;// 0:Dự án đã thực hiện trong 3 năm gần nhất || 1: Dự án đang thực hiện
}
