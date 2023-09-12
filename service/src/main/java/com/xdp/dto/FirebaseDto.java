package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class FirebaseDto {
    private Long cid;
    private String uid;
    private FirebaseDataNotiDTO dataNoti;
    private Map<String, Object> map;
}
