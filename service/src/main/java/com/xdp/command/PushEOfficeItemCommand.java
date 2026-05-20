package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PushEOfficeItemCommand implements Serializable {
    private String id;
    private String isSign;
    private String fileName;
    private String fileUrl;
}
