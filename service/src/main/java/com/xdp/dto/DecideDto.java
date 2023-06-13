package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class DecideDto {
    private String id; // id
    private String number; // số quyết định
    private Date releaseDate; // ngày ban hành
    private Date effectDate; // ngày hiệu lực
    private String releaseOffice; // cấp thẩm quyền
    private String description; // trích yếu
    private String type;
    private String ebiddingType;
    private String refType;
    private String prNumber;
}
