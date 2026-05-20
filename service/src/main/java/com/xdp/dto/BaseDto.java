package com.xdp.dto;

import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@MappedSuperclass
public class BaseDto  implements Serializable {
    private Instant createDate;
    private Instant modifiedDate;
    private Integer status;
    private String createBy;
    private String updateBy;
}
