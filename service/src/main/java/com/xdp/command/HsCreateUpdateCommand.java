package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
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

    private List<HsDetailCreateUpdateCommand> hsDetails;
}
