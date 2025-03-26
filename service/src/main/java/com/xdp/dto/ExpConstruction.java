package com.xdp.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * Kinh nghiệp hoạt động của khối kĩ thuât.
 * <p>
 * loai: thi công, tư vấn thiết kế, tư vấn QS, tư vấn giám sát
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExpConstruction {
    // danh sach du an
    List<ProjectConstructionDto> projects;
}
