package com.xdp.command;

import com.xdp.dto.NegotiationBuyerDto;
import com.xdp.dto.NegotiationVendorDto;
import com.xdp.dto.ReportCotentDto;
import com.xdp.dto.TotalPriceDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class NegoReportDetailFormUpdateCommand implements Serializable {
    private List<NegoReportDetailCreateUpdateCommand> details;
}
