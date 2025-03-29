package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AwardDto {
    String id;
    String time;
    String name;// tên giải thưởng
    String rank;
    String unitOfIssue;// Đơn vị cấp
    String filename; //Tên file tài liệu
    String attachmentId; // ID file tai lieu
}
