package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * Năng lực nhân sự
 *
 * Với các type 1 là: thi công, tư vấn thiết kế, tư vấn QS, tư vấn GS, PRO HH-DV
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmployeeCompetency1Dto {
    //bảng thông tin nhân sự
    List<EmployeeInformation> tables;

    /**
     * Thông tin nhân sự
     */
    @Data
    @SuperBuilder
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class EmployeeInformation {
        String position; // Vị trí
        Integer totalNumber; // Tổng số lượng
        Integer rankI; // Hạng I
        Integer rankII; // Hạng II
        Integer rankIII; // Hạng III
        Integer withQualification; // Có CCHN
        Integer withoutQualification; // Không có CCHN
    }
}
