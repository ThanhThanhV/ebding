package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class CheckListCompleteAndCreateCommand {
    private CheckListCompleteCommand completeCommand;
    private CheckListCreateCommand createCommand; // Document
}
