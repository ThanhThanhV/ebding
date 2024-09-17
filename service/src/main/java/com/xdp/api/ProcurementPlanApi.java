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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/procurement-plan")
public class ProcurementPlanApi {

    private final ProcurementPlanService procurementPlanService;

    @PostMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity createProcurementPlan(
            @Valid @RequestBody ProcurementPlanDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) throws Exception {

        return ResponseUtils.handlerSuccess( procurementPlanService.createProcurementPlan(payload, userId, companyId));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@PathVariable("id") Long id,
                                  @PathVariable("cid") Long companyId
                                  ) {
        return ResponseUtils.handlerSuccess(procurementPlanService.getDetai(id, companyId));
    }

    @GetMapping("")
    public Page<ProcurementPlan> filter(
            Pageable pageable) {
        return procurementPlanService.filter(pageable);
    }

//    @GetMapping("/filter")
//    public ResponseEntity<Page<ResponseEntity>> filter(
//            @Valid @RequestBody ProcurementPlanDto payload,
//            Pageable pageable) {
//
//        return ResponseUtils.handlerSuccess(procurementPlanService.filter(
//                payload,
//                pageable));
//    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity updateProcurementPlan(
            @PathVariable Long id,
            @RequestBody ProcurementPlanDto payload,
            @RequestHeader("uid") String userId) {

        return ResponseUtils.handlerSuccess( procurementPlanService.updateProcurementPlan(id, payload, userId));
    }

    @PutMapping("/{id}/status")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity<ProcurementPlan> updateProcurementPlanStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestHeader String userId) {

        return ResponseUtils.handlerSuccess(procurementPlanService.updateStatus(id, status, userId));
    }
}
