package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class DocumentCreateCommand implements Serializable {
    private Long companyId;
    private String application;
    private String prNumber;
    private String refType;
    private String refId;
    private String contentType;
    private String contentId;
    private String name;
    private String biddingPackageId;
    private String bìddingPackageCode;
}
