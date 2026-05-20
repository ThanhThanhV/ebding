package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BudgetDto {

    private String accountCode;
    private String levelCode;
    private String timeCode;
    private String unit;
    private String versionCode;
    private String value;

}
