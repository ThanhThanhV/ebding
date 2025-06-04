package com.xdp.dto.fm.response;

import com.xdp.dto.fm.ToleranceProfileDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ToleranceProfileResponse {

    List<ToleranceProfileDTO> validDTOs;
    List<ToleranceProfileDTO> errorDTOs;

    Integer countValid;
    Integer countError;

    boolean ignored;

}
