package com.xdp.dto;

import com.xdp.model.BiddingPackageLetter;
import com.xdp.model.BoRequestReportDecision;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.persistence.Column;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BoRequestReportDto {
    private String id;
    @Column(columnDefinition = "nvarchar(255)")
    private String biddingPackageCode;
    @Column(columnDefinition = "nvarchar(500)")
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
    private String expertTeamId;
    private String expertTeamApprovedRefNo;
    private String noteLeader;
    private String noteDeputyManager;
    private String authorLevel;
    private String noteBaseAndAdditional;
    private List<BoRequestReportVendorDto> vendors;
    private List<BoRequestReportDecision> decisions;
    private List<BiddingPackageLetter> extensionLetters;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
    private String reportNumber;
    private Long processInstanceId;
    private String borrState;

}
