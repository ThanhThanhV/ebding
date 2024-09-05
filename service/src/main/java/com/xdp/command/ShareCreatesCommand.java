package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ShareCreatesCommand implements Serializable {
    @NotNull
    private String refType; // entity
    @NotNull
    private String refId; // entity's id
    private String biddingPackageCode; // for bidding
    @NotNull
    private String grantType; // User/Group
    @NotNull
    private List<String> grantIds; // id of grant
    @NotEmpty
    private List<String> access; // OWNER/R/W/D/FU --> ;OWNER;R;W;D;F; --> Constants.SHARE_ACCESS_..
    private String isPublic; // TRUE / FALSE
}
