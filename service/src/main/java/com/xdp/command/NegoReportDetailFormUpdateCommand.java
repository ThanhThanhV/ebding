package com.xdp.command;

import com.xdp.dto.NegotiationBuyerDto;
import com.xdp.dto.NegotiationVendorDto;
import com.xdp.dto.ReportCotentDto;
import com.xdp.dto.TotalPriceDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class NegoReportDetailFormUpdateCommand implements Serializable {
    private String idPart;
    private NegoReportDetailCreateUpdateCommand details;
}
