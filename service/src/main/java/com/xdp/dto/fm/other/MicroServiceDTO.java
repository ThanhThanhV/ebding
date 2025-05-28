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
public class MicroServiceDTO extends XDPBaseDTO {

    String service;

    String description;

    Map<String, Object> cfg;

}
