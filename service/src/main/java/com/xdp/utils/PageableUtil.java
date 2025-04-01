package com.xdp.utils;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;

/**
 * Tiện ích để xử lý Pageable
 */
public class PageableUtil {

    /**
     * Tạo Pageable mới với các thuộc tính sắp xếp được chỉ định
     *
     * @param pageable Pageable gốc
     * @param sortOptions Mảng các chuỗi theo định dạng "thuộc tính,thứ tự" (ví dụ: "unitPrice,desc")
     * @return Pageable mới với các thuộc tính sắp xếp
     */
    public static Pageable withSort(Pageable pageable, String... sortOptions) {
        List<Sort.Order> orders = new ArrayList<>();

        for (String sortOption : sortOptions) {
            String[] parts = sortOption.split(",");
            String property = parts[0];
            Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1])
                    ? Sort.Direction.ASC : Sort.Direction.DESC;

            orders.add(new Sort.Order(direction, property));
        }

        return PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(orders)
        );
    }

    /**
     * Tạo Pageable mới chỉ với số trang và kích thước trang
     *
     * @param page Số trang (0-based)
     * @param size Kích thước trang
     * @return Pageable với trang và kích thước được chỉ định
     */
    public static Pageable of(int page, int size) {
        return PageRequest.of(page, size);
    }

    private PageableUtil() {
        // Private constructor to prevent instantiation
    }
}