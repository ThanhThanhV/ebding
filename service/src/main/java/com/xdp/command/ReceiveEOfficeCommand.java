package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class ReceiveEOfficeCommand implements Serializable {
    @NotNull
    private String documentNo;
    @NotNull
    private String type; //EP_123, 456
//    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "ddMMyyyyHHmmss", timezone="Asia/Ho_Chi_Minh")
    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "ddMMyyyyHHmmss")
    private Instant approvedDate;
    private String symbol;
    private String promulgateNumber;
    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "ddMMyyyyHHmmss")
    private Instant currentStepDate;
    private String currentStepId;
    private String currentStepName;
    private String nextStepId;
    private String nextStepName;
    @NotNull
    private String stepState;
    private String reason;
    @NotNull
    private String status;
    private String signSource; // same signMethod : self_approval, remote --> SignMethodEnum
    @Valid
    private List<ReceiveEOfficeItemCommand> files;

    public ReceiveEOfficeItemCommand findFileById(String id) {
        if (this.files == null) return null;
        for(ReceiveEOfficeItemCommand file: this.files) {
            if (Objects.equals(file.getId(), id)) return file;
        }
        return null;
    }
}
