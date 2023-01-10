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
public class BiddingDocumentPartDto {
    private String biddingDocumentId;
    private String part;
    private String processTime;
    private Long coverValue;
    private Long coverUnit;
}
