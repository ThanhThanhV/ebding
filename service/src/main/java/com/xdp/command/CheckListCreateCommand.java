package com.xdp.command;

import com.xdp.dto.CheckListPayloadDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class CheckListCreateCommand {
    private String biddingPackageCode;
    @NotNull
    private String type; // Document
    @NotNull
    private String refType; // Document
    @NotNull
    private String refId; // DocumentId
    private CheckListPayloadDto payload; // data json
    private String requireDone = "ANY"; // ALL, ANY
    private String masterUid; // buyerUid
    @NotNull
    private String title;
    private String content;
    @NotNull
    private List<String> involve;
    private String priority = "NORMAL";
}
