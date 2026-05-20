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
public class AdjustInvitationDocumentItemCommand implements Serializable {
    private String id;
    @NotNull
    private String positionInDocument;
    @NotNull
    private String approvedContent;
    @NotNull
    private String changeContent;
    private String description;
}
