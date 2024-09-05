package com.xdp.command;

import lombok.*;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class DocumentTrackingHistoryCommand implements Serializable {
    private String refType;
    private String refId;
    private String biddingPackageCode; // mã gói thầu
    @NotNull
    private String vendorCode; // mã nhà thầu
}
