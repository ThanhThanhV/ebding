package com.xdp.dto.fm.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public class XDPResponsePage<T> extends PageImpl<T> {

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public XDPResponsePage(@JsonProperty("content") List<T> content,
                           @JsonProperty("page") int number,
                           @JsonProperty("pageSize") int size,
                           @JsonProperty("total") Long totalElements,
                           @JsonProperty("pageable") JsonNode pageable,
                           @JsonProperty("last") boolean last,
                           @JsonProperty("totalPages") int totalPages,
                           @JsonProperty("sort") JsonNode sort,
                           @JsonProperty("first") boolean first,
                           @JsonProperty("numberOfElements") int numberOfElements) {
        super(content, PageRequest.of(number, size), totalElements);
    }

    public XDPResponsePage(List<T> content, Pageable pageable, long total) {
        super(content, pageable, total);
    }

    public XDPResponsePage(List<T> content) {
        super(content);
    }

}
