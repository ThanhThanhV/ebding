package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BudgetDto {

    private String accountCode;
    private String levelCode;
    private String timeCode;
    private String unit;
    private String versionCode;
    private String value;

}
