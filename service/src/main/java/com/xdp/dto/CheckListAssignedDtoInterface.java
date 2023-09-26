package com.xdp.dto;


import java.util.Date;

public interface CheckListAssignedDtoInterface {
    String getId();
    String getBiddingPackageCode();
    String getRefType();
    String getRefId();
    String getRequireDone();
    String getPayload();
    String getTitle();
    String getContent();
    String getState();
    String getUserId();
    String getUserState();
    Date getCreateDate();
    Date getModifiedDate();
    String getPriority();
}
