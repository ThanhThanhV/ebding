package com.xdp.command.filter;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DeliveryOrderFilter {
    String search;
    String uid;
    String poSupplierId;
    List<Short> deliveryOrderStatuses;
}
