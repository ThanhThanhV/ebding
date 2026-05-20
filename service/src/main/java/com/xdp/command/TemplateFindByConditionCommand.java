package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.time.Instant;
import java.util.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class TemplateFindByConditionCommand implements Serializable {
    private String groupCode;
    private String groupFunc;
    private String groupType;
    private String templeType;
    private String templeForm;
    private String templeMethod;
    private String templeRole;
    private String templeLanguage;
    private String templeAttachmentId;
    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private Instant startDate;
    private Boolean used;

    public String toQuery() {
        HashMap<String, String> fields = new HashMap<>();
        if (this.getGroupCode() != null) {
            fields.put("g.code", this.getGroupCode());
        }
        if (this.getGroupFunc() != null) {
            fields.put("g.functionGroup", this.getGroupFunc());
        }
        if (this.getGroupType() != null) {
            fields.put("g.type", this.getGroupType());
        }
        if (this.getTempleType() != null) {
            fields.put("t.type", this.getTempleType());
        }
        if (this.getTempleForm() != null) {
            fields.put("t.form", this.getTempleForm());
        }
        if (this.getTempleMethod() != null) {
            fields.put("t.method", this.getTempleMethod());
        }
        if (this.getTempleRole() != null) {
            fields.put("t.role", this.getTempleRole());
        }
        if (this.getTempleLanguage() != null) {
            fields.put("t.language", this.getTempleLanguage());
        }

        if (fields.isEmpty()) return null;

        Set<String> temp = new HashSet<>();
        for (Map.Entry<String, String> item : fields.entrySet()) {
            temp.add(item.getKey() + "=" + item.getValue());
        }
        return String.join(" AND ", temp);
    }
}
