package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
@Valid
public class BpVendorChangePushLetterStateCommand implements Serializable {
    @NotNull
    private String state;
    @NotNull
    private String biddingPackageLetterId;
}
