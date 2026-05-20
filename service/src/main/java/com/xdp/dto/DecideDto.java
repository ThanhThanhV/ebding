package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DecideDto {
    private String id; // id
    private String number; // số quyết định
    private Instant releaseDate; // ngày ban hành
    private Instant effectDate; // ngày hiệu lực
    private String releaseOffice; // cấp thẩm quyền
    private String description; // trích yếu
    private String type;
    private String ebiddingType;
    private String refType;
    private String prNumber;
}
