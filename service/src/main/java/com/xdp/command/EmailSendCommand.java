package com.xdp.command;

import com.xdp.ebiddinglib.command.SendEmailCommand;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EmailSendCommand extends SendEmailCommand {
    private String rfqNumber;
    private String biddingPackageCode;
    private Set<String> attachmentId;
    private String id;
    private String representative;
    private String buyerFullName;
    private List<String> shortName;
    private String formalName;
}
