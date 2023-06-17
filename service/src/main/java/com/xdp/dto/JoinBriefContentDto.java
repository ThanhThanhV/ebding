package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.HashMap;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class JoinBriefContentDto {
    private String id; // fileID in storage
    private String name; // fileName
    private String dest; // absolute path to file Server : eg "2023/ngs/ngsc",
    private HashMap<String, Object> acl; //
}
