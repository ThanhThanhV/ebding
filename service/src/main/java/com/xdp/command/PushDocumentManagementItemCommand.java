package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PushDocumentManagementItemCommand implements Serializable {

    private String application;
    private String refType;
    private String refId;
    private List<Map<String, Object>> fileInfo;

}
