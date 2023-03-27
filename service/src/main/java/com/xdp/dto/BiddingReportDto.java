package com.xdp.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.xdp.lib.utils.MapperUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingReportDto {
    private String id;
    private String code;
    private String type;
    private String state;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorSelectionMethod;
    private Date emitDate;
    private String decisions; // quyết định
    private String letters; // công văn
    private String propose;
    private String reason;

    public List<DecideDto> getDecisions() {
        try {
            if (this.decisions == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.decisions, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<DecideDto> getLetters() {
        try {
            if (this.letters == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.letters, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
