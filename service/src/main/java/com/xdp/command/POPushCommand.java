package com.xdp.command;

import com.xdp.dto.AttachmentsDto;
import com.xdp.dto.ErrorDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class POPushCommand implements Serializable {
    private POHeaderCommand poHeader;
    private List<POItemCommand> items;
    private List<AttachmentsDto> files;
    private List<ErrorDto> error;
}
