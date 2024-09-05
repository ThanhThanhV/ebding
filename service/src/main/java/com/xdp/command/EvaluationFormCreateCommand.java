package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationFormCreateCommand implements Serializable {
    @NotBlank
    private String name;
    @NotBlank
    private String biddingCode;
    private String biddingName;
    private String biddingType;
    private String biddingMethod;
    private String biddingForm;
}
