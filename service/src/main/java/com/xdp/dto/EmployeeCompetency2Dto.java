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
 * <p>
 * Với các type 2 là: PRO ĐVVH, Bảo hiểm
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmployeeCompetency2Dto {

    // danh sách thông tin khác
    List<OtherInFo> employeePolicys; // chế độ và thâm niên nhân viên
    List<OtherInFo> indexs; // chỉ số
    List<OtherInFo> seniorities; // thâm niên
    List<OtherInFo> scales; // Quy mô
    //bảng thông tin trình độ học vấn và Chứng chỉ
    List<StaffQualification> tables;

    @Data
    @SuperBuilder
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class OtherInFo {
        String title; // TIêu đề,
        String value; // Giá trị,
        String unit; // đơn vị
    }
    /**
     * Trình độ học vấn và Chứng chỉ
     */
    @Data
    @SuperBuilder
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    static class StaffQualification {
        private String position; // Chức vụ
        private boolean postGraduate; // Sau đại học
        private boolean university; // Đại học
        private boolean college; // Cao đẳng
        private boolean management; // Quản lý văn hành chung cư
        private boolean laborSafety; // An toàn lao động
        private boolean operationSafety; // An toàn vận hành
    }
}
