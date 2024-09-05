package com.xdp.dto;

import com.xdp.utils.StringFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ShareDto {
    private String id; // entity
    private String refType; // entity
    private String refId; // entity's id
    private String biddingPackageCode; // for bidding
    private String grantType; // User/Group
    private String grantId; // id of grant
    private List<String> accessList;
    private String isPublic; // TRUE / FALSE
}
