package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class NegoRequestDto {
    private String type; // loại kiến nghị
    private String content; // nội dung
    private List<NegotiationVendorDto> vendors; //nhà thầu
}
