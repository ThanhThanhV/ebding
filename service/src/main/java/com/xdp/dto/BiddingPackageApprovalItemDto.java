package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.command.BiddingPackageCancelCommand;
import com.xdp.model.BiddingPackagePart;
import com.xdp.utils.StringFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingPackageApprovalItemDto {
    private Long id;

    private Long biddingPackageApprovalId;
    private String itemId;
    private BigInteger quantity;
    private ItemDto item;
}
