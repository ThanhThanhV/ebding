package com.xdp.dto.fm.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkflowRequest {

    String level;

    String requestedBy;

    Long rootId;

    Long processInstanceId;

    String state;

}
