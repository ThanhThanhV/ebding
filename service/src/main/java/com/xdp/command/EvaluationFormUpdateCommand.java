package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EvaluationFormUpdateCommand implements Serializable {
    @NotBlank
    private String name;
    @NotBlank
    private String biddingCode;
    private String biddingName;
    private String biddingType;
    private String biddingMethod;
    private String biddingForm;
}
