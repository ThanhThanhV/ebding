package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BoRequestReportCreateUpdateCommand implements Serializable {
    @NotBlank
    private String biddingPackageCode;
    @NotBlank
    private String biddingPackageName;
    private Instant closeTime;
    private Instant openTime;
    private Instant newCloseTime;
    private Instant newOpenTime;
    private String biddingType;
    private Long extensionNumber;
    private String divisionRefNos;
    private String prNumbers;
    private Instant portalOnPublishDate;
    private Instant biddingDocumentPublish;
    private String description;
    private String reason;
    private String expertTeamId;
    private String expertTeamApprovedRefNo;
    private String authorLevel;
    private String noteBaseAndAdditional;
    private List<BoRequestReportVendorCommand> vendors;
    private List<BoRequestReportDecisionCommand> decisions;
    private String reportNumber;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class BoRequestReportDecisionCommand implements Serializable {
        private String type;
        private String decisionId;
        private String decisionRefNo;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class BoRequestReportVendorCommand implements Serializable {
        private List<String> biddingPackageVendorIds;
        //    2 loai: nha thau nop ho so de xuat, nha thau mua HSMT/HSYC
        private String state;
        //    danh sach nha thau nop HSMT/HSYC theo lan gia han thu bao nhieu
        private Long extensionTime;
        private String type;
    }
}
