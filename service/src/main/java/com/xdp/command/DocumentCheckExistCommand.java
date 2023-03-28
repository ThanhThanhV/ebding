package com.xdp.command;

import lombok.*;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class DocumentCheckExistCommand implements Serializable {
    private String name;
}
