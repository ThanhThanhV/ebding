package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReportSearchDto {
    private List<String> departmentIds; // Danh sách phòngIdban

    // Chỉ là NGÀY (FE gửi "yyyy/MM/dd", truy vấn so DATE(create_date) BETWEEN) → LocalDate.
    // Instant không parse được chuỗi thiếu giờ/múi giờ ("Error deserialize date").
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd")
    private LocalDate fromDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd")
    private LocalDate toDate;
}
