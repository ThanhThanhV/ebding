package com.xdp.api;

import com.xdp.dto.ProcurementPlanDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.ProcurementPlan;
import com.xdp.service.ProcurementPlanService;
import com.xdp.utils.constant.EBidPermission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;

@RestController
@RequiredArgsConstructor
@RequestMapping("/procurement-plan")
public class ProcurementPlanApi {

    private final ProcurementPlanService procurementPlanService;

    @PostMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity createProcurementPlan(
            @Valid @RequestBody ProcurementPlanDto payload,
            @RequestHeader String uId) throws Exception {


        ProcurementPlan newProcurementPlan = procurementPlanService.createProcurementPlan(payload, uId);

        return ResponseUtils.handlerSuccess(newProcurementPlan);
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@PathVariable("code") String id
                                  ) {
        return ResponseUtils.handlerSuccess(procurementPlanService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<ProcurementPlan>> filter(
            @RequestParam(required = false) String procurementPlanCode,
            @RequestParam(required = false) String procurementPlanName,
            @RequestParam(required = false) String year,
            @RequestParam(required = false) BigDecimal estimatedAmountMin,
            @RequestParam(required = false) BigDecimal estimatedAmountMax,
            @RequestParam(required = false) String fundingSourceId,
            @RequestParam(required = false) String responsibleUnitId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date createDateStart,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date createDateEnd,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date updateDateStart,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date updateDateEnd,
            @RequestParam(required = false, defaultValue = "1") Integer status,
            Pageable pageable) {

        Page<ProcurementPlan> result = procurementPlanService.filter(
                procurementPlanCode,
                procurementPlanName,
                year, estimatedAmountMin, estimatedAmountMax,
                fundingSourceId, responsibleUnitId, createDateStart, createDateEnd,
                updateDateStart, updateDateEnd, status,
                pageable);

        return ResponseUtils.handlerSuccess(result);
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity updateProcurementPlan(
            @PathVariable String id,
            @RequestBody ProcurementPlanDto payload,
            @RequestHeader String uId) {

        ProcurementPlan updatedProcurementPlan = procurementPlanService.updateProcurementPlan(id, payload, uId);

        return ResponseUtils.handlerSuccess(updatedProcurementPlan);
    }

    @PutMapping("/{id}/status")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity<ProcurementPlan> updateProcurementPlanStatus(
            @PathVariable String id,
            @RequestParam Integer status,
            @RequestHeader String uId) {

        ProcurementPlan updatedProcurementPlan = procurementPlanService.updateStatus(id, status, uId);

        return ResponseUtils.handlerSuccess(updatedProcurementPlan);
    }
}
