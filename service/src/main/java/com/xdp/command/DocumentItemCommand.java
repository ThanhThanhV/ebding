package com.xdp.command;

import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DocumentItemCommand implements Serializable {
    @NonNull
    private Boolean signRequired;
    @NonNull
    private String contentType;
    @NonNull
    private String contentId;
    @NonNull
    private String name;
    @NonNull
    private String fileLink;
    private String type;
    private String id;
    @NonNull
    private String titleName;
}
