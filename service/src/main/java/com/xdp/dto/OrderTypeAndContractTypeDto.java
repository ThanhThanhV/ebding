package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.model.SingleContractItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Arrays;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class OrderTypeAndContractTypeDto {
    private String orderType; // loại đơn hàng
    private String contractType; // loại hợp đồng
}
