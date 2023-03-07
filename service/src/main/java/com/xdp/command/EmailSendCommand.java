package com.xdp.command;

import com.xdp.bsrlib.command.SendEmailCommand;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.util.Set;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EmailSendCommand extends SendEmailCommand {
    private String rfqNumber;
    private String biddingPackageCode;
    private Set<String> attachmentId;
}
