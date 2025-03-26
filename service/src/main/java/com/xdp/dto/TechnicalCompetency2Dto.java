package com.xdp.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

/**
 * Năng lực kĩ thuật
 *
 * Với type: PRO ĐVVH
 * */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TechnicalCompetency2Dto {
    private String systemName; // Tên hệ thống/phần mềm
    private boolean isAvailable; // Có (true) / Không (false)
}
