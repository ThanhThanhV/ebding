package com.xdp.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * Kinh nghiệm hoạt động của khối nước ngoai`.

 * loại: NT Nước ngoài
 * */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExpForeign {
    // danh sach san pham cung cap
    List<ItemDto> items;
    // danh sach du an
    List<ProjectForeignDto> projects;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    static class ItemDto {
        String id;
        String itemId;//Tên hàng hoá cung cấp
        String role;// Vai tro nhà thầu trong dự án
    }

}
