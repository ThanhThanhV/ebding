package com.xdp.command;

import com.xdp.dto.SupplierSelectionResultItemDto;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SupplierSelectResultCommand implements Serializable {
    private Long id;
    @Column(unique = true)
    private String biddingPackageCode;
    private String selectionMethod;
    private String vendorCode;
    private String code;
    private Instant createDate;
    private String state;
    private Long processInstanceId;
    List<SupplierSelectionResultItemDto> items;
}
