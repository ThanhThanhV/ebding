package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class MoveAndGrantBidsCommand implements Serializable {
    @NotNull
    private String biddingPackageVendorId;
    @NotNull
    private List<SmbFileCommand.FileCommand> file;
}
