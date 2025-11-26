package com.xdp.command.filter;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BiddingPackageEmployeeFilter {
    private String rootId;
}
