package com.xdp.dto;

import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class HandleSituationLetterDto {
    private String id;
    private String biddingPackageCode;
    //    tieu de
    private String title;

    //    can cu phap ly
    private String legalBase;

    //    can cu bo sung
    private String additionalGrounds;

//    phuong thuc phat hanh ho so
    private String documentReleaseMethod;

    private String state;

    private List<HandleSituationDetailDto> hsDetails;

    public List<DecideDto> getLegalBases() {
        try {
            if (this.legalBase == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.legalBase, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
