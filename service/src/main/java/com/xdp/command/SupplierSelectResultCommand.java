package com.xdp.command;

import com.xdp.dto.SupplierSelectionResultItemDto;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class SupplierSelectResultCommand implements Serializable {
    private Long id;
    @Column(unique = true)
    private String biddingPackageCode;
    private String selectionMethod;
    private String vendorCode;
    private String code;
    private Date createDate;
    private String state;
    private Long processInstanceId;
    List<SupplierSelectionResultItemDto> items;
}
