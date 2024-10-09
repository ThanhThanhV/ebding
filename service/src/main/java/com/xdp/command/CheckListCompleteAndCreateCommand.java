package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class CheckListCompleteAndCreateCommand {
    private CheckListCompleteCommand completeCommand;
    private CheckListCreateCommand createCommand; // Document
}
