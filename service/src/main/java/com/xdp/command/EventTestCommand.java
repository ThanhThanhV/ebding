package com.xdp.command;

import com.xdp.dto.BiddingDocumentPartDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EventTestCommand implements Serializable {
    private Set<String> users;
    private String content;
    private String chanel;
}
