package com.xdp.command;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import java.io.Serializable;
import java.time.Instant;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Valid
public class BpPartCreateUpdateCommand implements Serializable {
    private String partCode;
    private String state;
    private Instant reOfferExpirationTime;
}
