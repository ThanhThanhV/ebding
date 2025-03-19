package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class PriceBankExcelDto {

    Integer no;
    List<String> fieldErrors;
    List<String> errorMessages;
}
