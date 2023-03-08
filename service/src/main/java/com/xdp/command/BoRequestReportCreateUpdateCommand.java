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
public class BoRequestReportCreateUpdateCommand implements Serializable {
    private String biddingPackageCode;
    private String biddingPackageName;
    private Date closeTime;
    private Date openTime;
    private Date newCloseTime;
    private Date newOpenTime;
    private String biddingType;
    private Long extensionNumber;
    private String divisionRefNos;
    private String state;
    private String prNumbers;
    private Date portalOnPublishDate;
    private Date biddingDocumentPublish;
    private String description;
    private String reason;
    private List<BoRequestReportVendorCommand> boRequestReportVendors;
    private List<BoRequestReportDecisionCommand> boRequestReportDecisions;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class BoRequestReportDecisionCommand implements Serializable{

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class BoRequestReportVendorCommand implements Serializable{
        private String biddingPackageVendorId;
        //    2 loai: nha thau nop ho so de xuat, nha thau mua HSMT/HSYC
        private String type;
        //    danh sach nha thau nop HSMT/HSYC theo lan gia han thu bao nhieu
        private Long extensionTime;
    }
}
