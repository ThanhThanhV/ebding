package com.xdp.dto.fm;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Danh muc: Co cau to chuc (Cha/Con)
public class LevelDTO extends XDPBaseDTO {

    Long id;

    String code;

    String name;

    String parentCode;

    String parentName;

    String description;

    Integer level;

    public LevelDTO(Long id, String code, String name, String parentCode, Integer status, String description) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.parentCode = parentCode;
        this.description = description;
        this.status = status;
    }

}
