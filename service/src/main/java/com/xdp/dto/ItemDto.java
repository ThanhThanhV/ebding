package com.xdp.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

/**
 * danh sách hàng hoá - dịch vụ cung cấp. Loại: NT Nước ngoài + PRO HH-DV Phục vụ dự án và PRO ĐVVH
 * */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemDto {
    String name;//Tên hàng hoá cung cấp
    String role;// Vai tro nhà thầu trong dự án
}
