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
}
