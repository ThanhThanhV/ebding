package com.xdp.dto;

import com.xdp.model.ProcurementPlan;
import com.xdp.model.ProcurementPlanItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ProcurementPlanDTO {
    private ProcurementPlan procurementPlan;
    private List<ProcurementPlanItem> procurementPlanItems;
}
