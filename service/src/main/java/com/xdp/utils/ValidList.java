package com.xdp.utils;

import lombok.Data;
import jakarta.validation.Valid;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class ValidList<E> implements Serializable {

    @Valid
    private List<E> list = new ArrayList<>();
}
