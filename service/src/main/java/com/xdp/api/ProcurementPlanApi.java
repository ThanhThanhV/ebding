package com.xdp.api;

import com.xdp.dto.ProcurementPlanDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.ProcurementPlan;
import com.xdp.service.ProcurementPlanService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/procurement-plan")
public class ProcurementPlanApi {

    private final ProcurementPlanService procurementPlanService;

    @PostMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity createProcurementPlan(
            @RequestBody ProcurementPlanDto payload,
            @RequestParam String userId) {

        ProcurementPlan newProcurementPlan = procurementPlanService.createProcurementPlan(payload, userId);

        return ResponseUtils.handlerSuccess(newProcurementPlan);
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@PathVariable("code") String id
                                  ) {
        return ResponseUtils.handlerSuccess(procurementPlanService.findById(id));
    }

    @GetMapping("/procurement-plans")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public Page<ProcurementPlan> getProcurementPlans(
            @RequestParam(required = false) String procurementPlanCode,
            @RequestParam(required = false) String procurementPlanName,
            @RequestParam(required = false) String year,
            @RequestParam(required = false) BigDecimal estimatedAmount,
            @RequestParam(required = false) String fundingSourceId,
            @RequestParam(required = false) String responsibleUnitId,
            @RequestParam(required = false) String createBy,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return procurementPlanService.getProcurementPlans(procurementPlanCode, procurementPlanName, year, estimatedAmount, fundingSourceId, responsibleUnitId, createBy, status, page, size);
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity updateProcurementPlan(
            @PathVariable String id,
            @RequestBody ProcurementPlanDto payload,
            @RequestParam String userId) {

        ProcurementPlan updatedProcurementPlan = procurementPlanService.updateProcurementPlan(id, payload, userId);

        return ResponseUtils.handlerSuccess(updatedProcurementPlan);
    }

    @PutMapping("/{id}/status")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity<ProcurementPlan> updateProcurementPlanStatus(
            @PathVariable String id,
            @RequestParam Integer status,
            @RequestParam String userId) {

        ProcurementPlan updatedProcurementPlan = procurementPlanService.updateStatus(id, status, userId);

        return ResponseUtils.handlerSuccess(updatedProcurementPlan); // Trả về HTTP 200 và bản ghi vừa cập nhật
    }
}
