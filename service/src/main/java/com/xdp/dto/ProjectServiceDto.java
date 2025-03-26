package com.xdp.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

/**
 * Danh sách Dự án đã thực hiện với khối dịch vụ.

 * Type: PRO HH-DV Phục vụ dự án và PRO ĐVVH
 * */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectServiceDto {
    String year;// năm thực hiện dự án
    String customer;// khách hàng
    String project;// tên dự án
    String cost;// Giá trị của dự án
    String typeOf;
    /**
     * Với type = 0: Dự án đã thực hiện trong 3 năm gần nhất
     * -> info: tài liệu đính kèm

     * Với type = 1: Dự án đang thực hiện
     * -> info: Xếp hạng dự án
     * */
    String info;
    String attachmentId;// id File đính kèm
    Integer projectType;// 0:Dự án đã thực hiện trong 3 năm gần nhất || 1: Dự án đang thực hiện

}
