package com.xdp.dto;

import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.persistence.Column;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class HandleSituationVendorDto {
    private String id;
    private String handleSituationLetterId;
    private String partCode;
    private String categoryCode;
    private String vendorCode;
    private String vendorName;
    private String email;
    private String rank;
    private BigDecimal bidAmount;
    private Boolean negotiateInvitation;
    private String state;
    private String groupVersion;
    private String representative; // người đại diện
    private Date situationSubmitDate; // ngày báo giá
}
