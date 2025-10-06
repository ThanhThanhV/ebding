package com.xdp.process;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExcelHeader {
    private String code;
    private String name;
    private String value;
    private Map<String, Object> style;
    private String typeValue = "text";
    private Map<String, Object> props = new ConcurrentHashMap<>();
    private String comment; // 🟨 thêm dòng này

    @JsonIgnore
    private ExcelHeader parent;
    private List<ExcelHeader> children;

    public ExcelHeader(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public ExcelHeader(String code, String name, String typeValue) {
        this.code = code;
        this.name = name;
        this.typeValue = typeValue;
    }

    public ExcelHeader(String code, String name, Map<String, Object> style) {
        this.code = code;
        this.name = name;
        this.style = style;
    }

    public ExcelHeader(String code, String name, Map<String, Object> style, String typeValue) {
        this.code = code;
        this.name = name;
        this.style = style;
        this.typeValue = typeValue;
    }

    public ExcelHeader(String code, String name,
            Map<String, Object> style, Map<String, Object> props) {
        this.code = code;
        this.name = name;
        this.style = style;
        this.props = props;
    }

    public ExcelHeader(String code, String name,
            Map<String, Object> style, Map<String, Object> props, String comment) {
        this.code = code;
        this.name = name;
        this.style = style;
        this.props = props;
        this.comment = comment;
    }

    public String getComment() {
        return comment;
    }
}
