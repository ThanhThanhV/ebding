package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DecisionCommand implements Serializable {
    private String id;
    @NotNull
    private String decisionId;
    private String number; // số quyết định
    private Instant releaseDate; // ngày ban hành
    private Instant effectDate; // ngày hiệu lực
    private String releaseOffice; // cấp thẩm quyền
    private String description; // trích yếu
    @NotNull
    private String type;
    private String refType;
    private String ebiddingType;
}
