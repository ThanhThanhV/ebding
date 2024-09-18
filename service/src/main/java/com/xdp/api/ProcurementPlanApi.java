package com.xdp.api;

import com.xdp.dto.ProcurementPlanDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.ProcurementPlanService;
import com.xdp.utils.constant.EBidPermission;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/procurement-plan")
@Transactional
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
    public ResponseEntity getDetail(@PathVariable("id") Long id,
                                  @RequestHeader("cid") Long companyId
                                  ) {
        return ResponseUtils.handlerSuccess(procurementPlanService.getDetail(id, companyId));
    }

    @GetMapping("")
    public ResponseEntity filter(
            @RequestParam(required = false) List<Integer> status,
            @RequestParam(required = false) List<Long> departmentId,
            @RequestParam(required = false) List<Long> fundingSourceId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String planCode,
            @RequestHeader("cid") Long companyId,
            Pageable pageable) {
        return ResponseUtils.handlerSuccess(procurementPlanService.customFilter(status,departmentId,fundingSourceId, year, planCode, pageable, companyId));
    }

    @PutMapping("")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity update(
            @RequestBody ProcurementPlanDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess( procurementPlanService.updateProcurementPlan(payload, userId, companyId));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity delete(
            @PathVariable Long id,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess( procurementPlanService.delete(id, userId, companyId));
    }
}
