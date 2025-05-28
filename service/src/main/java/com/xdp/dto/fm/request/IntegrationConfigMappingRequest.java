package com.xdp.dto.fm.request;

import com.xdp.dto.fm.IntegrationConfigMappingDTO;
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
public class IntegrationConfigMappingRequest {

    Set<Long> deleteIds;

    List<IntegrationConfigMappingDTO> mappingDTOs;

}
