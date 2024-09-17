package com.xdp.dto;

import com.xdp.model.ProcurementPlan;
import com.xdp.model.ProcurementPlanItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementPlanDto {

    private ProcurementPlan procurementPlan;
    private List<ProcurementPlanItem> listProcurementPlanItem;
}
