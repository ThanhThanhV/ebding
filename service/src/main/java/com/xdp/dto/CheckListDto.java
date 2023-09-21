package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.utils.enums.CheckListStateEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.persistence.Column;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
    private Date createDate;

    public String getLastState() {
        if (this.state.equals(CheckListStateEnum.COMPLETED.getValue())) {
            return this.state;
        }
        return this.userState;
    }

    public CheckListPayloadDto getPayload() {
        try {
            return new Gson().fromJson(this.payload, CheckListPayloadDto.class);
        } catch (Exception e) {
            return new CheckListPayloadDto();
        }
    }
}
