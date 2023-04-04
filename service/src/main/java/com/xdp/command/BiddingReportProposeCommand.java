package com.xdp.command;

import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingReportProposeCommand implements Serializable {
    @NotNull
    private String partCode;
    @NotNull
    private DecisionCommand decision; // số công văn mời đàm phán trả vè từ EO
    @NotNull
    private String propose; // Kiến nghị của phần
}
