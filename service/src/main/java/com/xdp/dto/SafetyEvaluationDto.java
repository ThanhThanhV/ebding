package com.xdp.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

/**
 * Đánh giá an toàn
 */

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SafetyEvaluationDto {
    Integer type;
    String title;
    Object value;
    String unit;// type:Bảo hiểm ->  Đơn vị tính
    String note;// type: Thi công -> ghi chú
}
