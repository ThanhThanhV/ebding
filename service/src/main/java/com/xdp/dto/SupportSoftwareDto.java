package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

/**
 * Năng lực kĩ thuật:
 *
 * Với type: PRO ĐVVH
 *
 * Danh sách Phần mềm/giải pháp hỗ trợ quản lý
 * */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SupportSoftwareDto {
    private String systemName; // Tên hệ thống/phần mềm
    private boolean isAvailable; // Có (true) / Không (false)
}
