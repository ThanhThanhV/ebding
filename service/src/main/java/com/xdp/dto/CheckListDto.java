package com.xdp.dto;


import com.xdp.utils.JsonUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xdp.utils.enums.CheckListStateEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.Column;
import java.text.SimpleDateFormat;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class CheckListDto {
    private String id;
    private String biddingPackageCode;
    private String type;
    private String refType;
    private String refId;
    private String payload;
    private String requireDone;
    private String masterUid;
    private String title;
    private String content;
    private String state;
    private String userState;
    private String userId;
    private String priority;
    private Instant createDate;
    @JsonIgnore
    private Instant modifiedDate;

    public String getLastState() {
        if (this.state.equals(CheckListStateEnum.COMPLETED.getValue())) {
            return this.state;
        }
        return this.userState;
    }

    public CheckListPayloadDto getPayload() {
        try {
            return JsonUtils.fromJson(this.payload, CheckListPayloadDto.class);
        } catch (Exception e) {
            return new CheckListPayloadDto();
        }
    }

    public String getCreateDate() {
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy | HH:mm");
        return formatter.format(createDate).toString();
    }

    public String getCompleteDate() {
        if (this.getLastState().equals(CheckListStateEnum.COMPLETED.getValue())) {
            SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy | HH:mm");
            return formatter.format(modifiedDate).toString();
        }
        return "";
    }

    public String getPriority() {
        if (priority == null) return "NORMAL";
        return priority;
    }
}
