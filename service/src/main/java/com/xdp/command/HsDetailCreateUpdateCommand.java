package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class HsDetailCreateUpdateCommand implements Serializable {
    private String categoryCode;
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
    private Date negotiationTime;
    //    noi dung dam phan
    private List<String> negotiationContent;

    //    pp dieu chinh du toan
    //    ghi chu
    private String remark;

    private List<HsVendorCommand> vendors;

    //    moi chao lai gia
    //    thoi diem het han chao lai gia
    private Date reOfferExpirationTime;

    //    ke hoach chao lai gia
    //    cac field cac buoc tien hanh, thoi gian dụ kien, ngay thu
    private List<ReOfferPlanCommand> reOfferPlan;
}
