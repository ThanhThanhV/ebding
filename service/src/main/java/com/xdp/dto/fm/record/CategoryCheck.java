package com.xdp.dto.fm.record;

import com.xdp.dto.fm.other.CategoryDTO;

import java.util.Map;

public record CategoryCheck(String code, Map<String, CategoryDTO> map, String key) {
}
