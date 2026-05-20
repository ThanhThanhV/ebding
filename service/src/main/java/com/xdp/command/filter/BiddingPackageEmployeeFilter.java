package com.xdp.command.filter;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BiddingPackageEmployeeFilter {
    private String rootId;
}
