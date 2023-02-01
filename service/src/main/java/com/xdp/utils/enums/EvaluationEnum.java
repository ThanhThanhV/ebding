package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum EvaluationEnum {
    DGTHLHSDT("DGTHLHSDT"),
    DGTHLHSDXKT("DGTHLHSDXKT"),
    DGTHLHSDXTC("DGTHLHSDXTC"),
    DGTHLNLKN("DGTHLNLKN"),
    DGNSCC("DGNSCC"),
    DGNTPDB("DGNTPDB"),
    DGKT("DGKT"),
    DGTC("DGTC"),
    DGKTDVPAKTTT("DGKTDVPAKTTT");
    private final String value;

    EvaluationEnum(String value){
        this.value = value;
    }
}
