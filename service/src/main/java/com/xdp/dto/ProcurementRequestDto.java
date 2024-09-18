package com.xdp.dto;

import com.xdp.model.ProcurementRequest;
import com.xdp.model.ProcurementRequestItem;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestDto {
    private ProcurementRequest procurementRequest;
    private List<ProcurementRequestItem> listProcurementRequestItem;
}
