package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.command.BiddingPackageCancelCommand;
import com.xdp.model.BiddingPackagePart;
import com.xdp.utils.StringFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingPackageApprovalItemDto {
    private Long id;

    private Long biddingPackageApprovalId;
    private String itemId;
    private BigInteger quantity;
    private ItemDto item;
}
