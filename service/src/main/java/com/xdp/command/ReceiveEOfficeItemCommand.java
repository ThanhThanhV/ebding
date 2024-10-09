package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ReceiveEOfficeItemCommand implements Serializable {
    @NotNull
    private String id;
    @NotNull
    private String fileName;
    @NotNull
    private String fileUrl;
    private String isSign;

    public String getIsSign() {
        if (this.isSign == null) return "TRUE";
        return this.isSign;
    }
}
