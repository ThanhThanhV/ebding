package com.xdp.dto.fm;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Danh muc: Doi tuong nghiep vu
public class BusinessObjectDTO extends XDPBaseDTO {

    String application;

    String code;

    String name;

    String description;

}