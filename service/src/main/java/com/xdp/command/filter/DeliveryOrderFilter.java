package com.xdp.command.filter;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DeliveryOrderFilter {
    String search;
    String uid;
    String vendorCode;
    List<Short> deliveryOrderStatuses;
    List<String> createdByIds;
    List<String> vendorCodelist;
    private Instant fromDueDate;
    private Instant toDueDate;
}
