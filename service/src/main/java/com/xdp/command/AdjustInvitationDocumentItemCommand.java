package com.xdp.command;

import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
