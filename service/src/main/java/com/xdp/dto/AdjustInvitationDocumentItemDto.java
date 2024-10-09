package com.xdp.dto;

import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class AdjustInvitationDocumentItemDto {
    private String id;
    private String positionInDocument;
    private String approvedContent;
    private String changeContent;
    private String description;
}
