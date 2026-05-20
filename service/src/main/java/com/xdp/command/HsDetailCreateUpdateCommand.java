package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class HsDetailCreateUpdateCommand implements Serializable {
    private String categoryCode;
    private String categoryName;
    private String partCode;
    //    ket qua danh gia
    private String evaluationResult;
    //    phuong phap xu ly tinh huong
    private String handleSituationMethod;
    //    bao cao tinh huong
    private String report;
    //    kien nghi
    private String propose;
    //    thoi gian dam phan
    private Instant negotiationTime;
    //    noi dung dam phan
    private List<String> negotiationContent;

    //    pp dieu chinh du toan
    //    ghi chu
    private String remark;

//    nguon von su dung cho dieu chinh du toan
    private String fundResource;

    private List<HsVendorCommand> vendors;
}
