package com.xdp.dto.fm;

import com.xdp.utils.AppConstants;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// Thong bao loi
public class MessageBaseDTO {

    // Loai thong bao: success, duplicate, warning, error
    AppConstants.MessageType messageType;

    // Thong bao loi
    String message;

}
