package com.xdp.api;

import com.xdp.dto.ProcurementPlanDto;
import com.xdp.dto.ProcurementPlanFilter;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.ProcurementPlan;
import com.xdp.service.ProcurementPlanService;
import com.xdp.utils.constant.EBidPermission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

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
            @RequestHeader("cid") Long companyId,
            Pageable pageable) {
        return ResponseUtils.handlerSuccess(procurementPlanService.customFilter(status,departmentId,fundingSourceId, year, pageable, companyId));
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity update(
            @PathVariable Long id,
            @RequestBody ProcurementPlanDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess( procurementPlanService.updateProcurementPlan(id, payload, userId, companyId));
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
