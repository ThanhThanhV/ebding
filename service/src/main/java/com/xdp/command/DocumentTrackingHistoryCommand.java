package com.xdp.command;

import lombok.*;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DocumentTrackingHistoryCommand implements Serializable {
    private String refType;
    private String refId;
    private String biddingPackageCode; // mã gói thầu
    @NotNull
    private String vendorCode; // mã nhà thầu
}
