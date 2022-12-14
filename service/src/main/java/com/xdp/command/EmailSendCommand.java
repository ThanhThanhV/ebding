package com.xdp.command;

import com.xdp.bsrlib.command.SendEmailCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EmailSendCommand extends SendEmailCommand {
    private String rfqNumber;
    private boolean sendRFQAgain;
}
