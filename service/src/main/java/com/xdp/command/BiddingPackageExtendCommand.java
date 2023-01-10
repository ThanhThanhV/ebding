package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingPackageExtendCommand implements Serializable {
    private Date renewTime;
    @NotBlank
    private String refId;
    @NotBlank
    private String refType;
    @NotBlank
    private String state;
}
