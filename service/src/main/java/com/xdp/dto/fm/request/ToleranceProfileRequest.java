package com.xdp.dto.fm.request;

import com.xdp.dto.fm.ToleranceProfileDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Set;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ToleranceProfileRequest {

    String type;

    boolean isThrow;

    Set<Long> deleteIds;

    List<ToleranceProfileDTO> toleranceProfileDTOs;

}
