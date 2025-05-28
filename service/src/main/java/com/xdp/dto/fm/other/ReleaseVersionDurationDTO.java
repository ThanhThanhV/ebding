package com.xdp.dto.fm.other;

import com.xdp.dto.fm.XDPBaseDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReleaseVersionDurationDTO extends XDPBaseDTO {

    String versionCode;

    String versionName;

    String durationCode;

    Boolean checkRelease;

}
