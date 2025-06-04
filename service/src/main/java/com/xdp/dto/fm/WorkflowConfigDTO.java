package com.xdp.dto.fm;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Thiet lap: Cau hinh Quy trinh
public class WorkflowConfigDTO extends XDPBaseDTO {

    String code;

    String name;

    String entity;

    String entityType;

    String description;

}
