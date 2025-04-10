package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * Kinh nghiệp hoạt động khối bảo hiểm
 * <p>
 * loại: NT bảo hiểm
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExpInsurance {
    // Thông tin Dịch vụ cung cấp
    ServiceOptions options;

    // Các thông tin khác
    List<OtherInfo> rank; // xếp hạng
    List<OtherInfo> serviceQuality; // chất lượng dịch vụ
    List<OtherInfo> manageTransparency; //quản lý và minh bạch thông tin
    List<OtherInfo> claimHandlingPerf; // yêu cau bồi thường

    // danh sach du an
    List<ProjectInsuranceDto> projects;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class ServiceOptions {
        boolean isBroker; // Môi giới
        boolean isConsulting; // Tư vấn
        boolean isInsuranceBusiness; // Kinh doanh bảo hiểm
        boolean isLossAssessment; // Giám định tổn thất
        boolean isOther; // Khác
    }
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class OtherInfo {
        String title;
        String value;
        String unit;
    }
}
