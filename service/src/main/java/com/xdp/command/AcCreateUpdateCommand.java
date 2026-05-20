package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class AcCreateUpdateCommand implements Serializable {
    private String categoryCode;
    private String appraisalComment;
    private List<AcDetailCreateUpdateCommand> appraisalContentDetails;
}
