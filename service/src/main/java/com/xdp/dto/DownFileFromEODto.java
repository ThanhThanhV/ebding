package com.xdp.dto;

import com.xdp.ebiddinglib.utils.enums.*;
import com.xdp.lib.utils.MessageContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.*;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DownFileFromEODto {
    private String url;
    private String name;
    private String application;
    private String refType;
    private String refId;
}
