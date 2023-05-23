package com.xdp.dto;

import com.xdp.ebiddinglib.utils.enums.*;
import com.xdp.lib.utils.MessageContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.*;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class DownFileFromEODto {
    private String url;
    private String name;
    private String application;
    private String refType;
    private String refId;
}
