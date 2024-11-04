package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BpForLetterCriteria {
    private String query;
    private List<String> biddingPackageState;
    private List<String> biddingDocumentState;
    private List<String> biddingType;
    private List<String> vendorSelectionMethod;
    private List<String> contractType;
    private List<String> biddingPackageType;
    private String typeLetter;
    private String includeBiddingPackage;
    private String type;
}
