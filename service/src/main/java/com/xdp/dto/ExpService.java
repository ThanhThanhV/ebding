package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * Kinh nghiệp hoạt động khối dich vụ.

 * loại: PRO HH-DV Phục vụ dự án và PRO ĐVVH
 * */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExpService {
    // danh sach san pham cung cap
    List<ItemDto> items;
    // danh sach du an
    List<ProjectServiceDto> projects;

    /**
     * danh sách hàng hoá - dịch vụ cung cấp. Loại: NT Nước ngoài + PRO HH-DV Phục vụ dự án và PRO ĐVVH
     * */
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class ItemDto {
        String id;
        String itemId;//Tên hàng hoá cung cấp
        String role;// Vai tro nhà thầu trong dự án
    }

}
