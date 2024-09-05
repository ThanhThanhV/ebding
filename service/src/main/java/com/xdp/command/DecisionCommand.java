package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class DecisionCommand implements Serializable {
    @NotNull
    private String id;
    @NotNull
    private String number; // số quyết định
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date releaseDate; // ngày ban hành
    @NotNull
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    // FE send to 2023-02-23T16:46:45+0700
    private Date effectDate; // ngày hiệu lực
    private String releaseOffice; // cấp thẩm quyền
    private String description; // trích yếu
    private String type;
    private String refType;
    private String ebiddingType;
}
