package com.xdp.dto;


import java.time.Instant;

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
    Instant getCreateDate();
    Instant getModifiedDate();
    String getPriority();
}
