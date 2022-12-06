package com.xdp.event.common;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;

@Getter
@ToString
@EqualsAndHashCode
public class GenericInternalEvent<T> implements Serializable {
    private final Long companyId;
    private final T data;

    public GenericInternalEvent(Long companyId, T data){
        this.companyId = companyId;
        this.data = data;
    }
}
