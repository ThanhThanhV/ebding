package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class HsCreateUpdateCommand implements Serializable {
    @NotNull
    private String biddingPackageCode;
    //    tieu de
    private String title;

    //    can cu phap ly
//    convert json to string
    private List<DecisionCommand> legalBase;

    //    can cu bo sung
    private String additionalGrounds;

    //    phuong thuc phat hanh ho so
    private String documentReleaseMethod;

    //    moi chao lai gia
    //    thoi diem het han chao lai gia
    private Date reOfferExpirationTime;

    //    ke hoach chao lai gia
    //    cac field cac buoc tien hanh, thoi gian dụ kien, ngay thu
    private List<ReOfferPlanCommand> reOfferPlan;

    private List<HsDetailCreateUpdateCommand> hsDetails;
}
