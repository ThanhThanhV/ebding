package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class MoveAndGrantBidsCommand implements Serializable {
    @NotNull
    private String biddingPackageVendorId;
    @NotNull
    private List<SmbFileCommand.FileCommand> file;
}
