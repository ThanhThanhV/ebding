package com.xdp.dto.fm.other;

import com.xdp.dto.fm.XDPBaseDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CategoryDTO extends XDPBaseDTO {

    String code;

    String name;

    String type;

    String parentCode;

    String description;

    Map<String, Object> config;

}
