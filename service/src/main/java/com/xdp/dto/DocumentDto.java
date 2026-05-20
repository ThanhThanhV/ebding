package com.xdp.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.lib.utils.MapperUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.json.JSONParser;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DocumentDto {
    private String id;
    private String type;
    private String application;
    private String biddingPackageCode; // mã gói thầu
    private String refType;
    private String refId;
    private String contentType;
    private String contentId;
    private Integer status;
    private String name;
    private String session;
    private String createDate;
    private String createBy;
    private String updateDate;
    private String updateBy;
    private String payload;
    private String ref;
    private String approvalFileId;
    private String state;
    private String notes;
    private String code;
    private Boolean hasSecret;
    private Long version;
    private String secretDisplay;
    private Instant decodeSecretDate;
    private Instant approvedDate;
    private Integer downCount;
    private String signSource; // null (eoffice) or agreement
    private String agreeState; // trạng thái ký nhà thầu
    private Integer isPublic;
    private String lastFileId;
    private Integer count;
    private String reason;
    private String length;
    private List<HistoryDocumentDto> history;
    private Long documentId;
    private String titleName;

    public Integer getDownCount() {
        if (downCount == null) return 0;
        return this.downCount;
    }
    public Object getPayload() {
        try {
            if (this.payload == null) {
                return null;
            }
            Object jsonData = new ObjectMapper().readValue(this.payload, Object.class);
            return MapperUtils.map(jsonData, PayloadSignResponseDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public String getApprovedDate() {
        try {
            if (this.approvedDate == null) {
                return null;
            }
            SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
            return formatter.format(this.approvedDate).toString();
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public Integer getIsPublic() {
        if (isPublic == null) return 0;
        return this.isPublic;
    }

    public String getLastFileId() {
        if (this.approvalFileId != null) return this.approvalFileId;
        if (this.notes != null) return this.notes;
        return null;
    }

    public String getTitleName() {
        if (this.titleName != null) return this.titleName;
        return this.name;
    }
}
