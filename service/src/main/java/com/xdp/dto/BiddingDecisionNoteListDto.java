package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingDecisionNoteListDto {
    private String id;
    private String type;
    private String code;
    private String state;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String propose;
    private String reason;
    private String partNumbers;
    private String bdnState;
    private Long processInstanceId;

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
}
