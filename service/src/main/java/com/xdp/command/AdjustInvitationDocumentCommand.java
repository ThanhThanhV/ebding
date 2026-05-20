package com.xdp.command;

import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class AdjustInvitationDocumentCommand implements Serializable {
    @NotNull
    private String title;
    private String additionalBaseOn;
    @NotNull
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorSelectionMethod;
    private String biddingType;
    private List<DecisionCommand> letters; // công văn
    @Valid
    private ValidList<AdjustInvitationDocumentItemCommand> items; // danh mục
}
