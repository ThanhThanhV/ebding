package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PurchaseRequisitionCreateCommand implements Serializable {
    @Valid
    private PRCreateCommand prCommand;
    @Valid
    private List<PRItemCreateCommand> prItemCommand;
    private List<PRAttachmentCommand> prAttachmentCommand;
}
