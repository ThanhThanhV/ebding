package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class DecisionCommand implements Serializable {
    private String id;
    private String decisionId;
    @NotNull
    private String number; // số quyết định
    private Date releaseDate; // ngày ban hành
    @NotNull
    private Date effectDate; // ngày hiệu lực
    private String releaseOffice; // cấp thẩm quyền
    private String description; // trích yếu
    private String type;
    private String refType;
    private String ebiddingType;
}
