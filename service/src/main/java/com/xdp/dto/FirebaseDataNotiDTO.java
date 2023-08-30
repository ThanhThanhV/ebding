package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class FirebaseDataNotiDTO {

    private String collapseKey;

    private String event;

    private String args;

    private List<Object> params;

    private String code;

    private String action;

    private String application;

}
