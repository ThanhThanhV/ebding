package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.model.SingleContractItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class OrderTypeAndContractTypeDto {
    private String orderType; // loại đơn hàng
    private String contractType; // loại hợp đồng
}
