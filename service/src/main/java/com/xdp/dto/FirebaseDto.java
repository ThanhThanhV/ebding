package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class FirebaseDto {
    private Long cid;
    private String uid;
    private FirebaseDataNotiDTO dataNoti;
    private Map<String, Object> map;
}
