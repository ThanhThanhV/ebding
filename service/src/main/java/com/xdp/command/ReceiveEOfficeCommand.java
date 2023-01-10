package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ReceiveEOfficeCommand implements Serializable {
    @NotBlank
    private String documentNo;
    @NotBlank
    private String state; // EOStateEnum
    private String reason;
    @NotBlank
    private String type; //EP_123, 456
    private String symbol;
    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "ddMMyyyy HHmmss")
    private Date approvedDate;
    @NotBlank
    private List<ReceiveEOfficeItemCommand> files;
}
