package com.xdp.dto;

import com.google.gson.Gson;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class AdjustInvitationDocumentDto {
    private String uuid;
    private Long id;
    private String title;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorSelectionMethod;
    private String biddingType;
    private String additionalBaseOn;
    private String state;
    private String letters; // công văn
    private List<AdjustInvitationDocumentItemDto> items;

    private String aidState;
    private Long processInstanceId;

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
