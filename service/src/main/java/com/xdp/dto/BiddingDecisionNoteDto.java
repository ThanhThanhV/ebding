package com.xdp.dto;

import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingDecisionNoteDto {
    private String id;
    private String code;
    private String type;
    private String state;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorSelectionMethod;
    private String decisions; // quyết định
    private String propose;
    private String reason;
    private String partNumbers;
    private String evaluationResult;
    private String suggest;
    private String basedOn;
    private String changeContent;
    private String sentEmailVendors;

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

    public List<ChangeContentDto> getChangeContent() {
        try {
            if (this.changeContent == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.changeContent, ChangeContentDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<String> getPartNumbers() {
        try {
            if (this.partNumbers == null) {
                return null;
            }
            // split có thể có nhiều --> ;ALL;1;2;3; --> remove first and last character of string
            return Arrays.asList(this.partNumbers.substring(1, this.partNumbers.length() - 1).split(";"));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<String> getSentEmailVendors() {
        try {
            if (this.sentEmailVendors == null) {
                return new ArrayList<>();
            }
            return Arrays.asList(this.sentEmailVendors.substring(1, this.sentEmailVendors.length() - 1).split(";"));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return new ArrayList<>();
        }
    }

}
