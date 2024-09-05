package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.EaCreateUpdateCommand;
import com.xdp.command.EaStateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EstimateAppraisalService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/estimate-appraisal")
public class EstimateAppraisalApi {
    private final EstimateAppraisalService estimateAppraisalService;

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @PathVariable String id){
        return ResponseUtils.handlerSuccess(estimateAppraisalService.findOne(companyId, actorId, id));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity createOrUpdate(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @RequestBody @Valid EaCreateUpdateCommand command){
        try{
            return ResponseUtils.handlerSuccess(estimateAppraisalService.createOrUpdate(companyId, actorId, command));
        }catch (Exception ex){
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/purchase-requisition/{prNumber}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findByPrNumber(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @PathVariable String prNumber){
        return ResponseUtils.handlerSuccess(estimateAppraisalService.findByPrNumber(companyId, actorId, prNumber));
    }

    @GetMapping("/purchase-requisition/{prNumber}/latest")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findActiveEaByPrNumber(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @PathVariable String prNumber){
        return ResponseUtils.handlerSuccess(estimateAppraisalService.findActiveEstimateAppraisal(companyId, actorId, prNumber));
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId,
                                      @RequestHeader("uid") String actorId,
                                      @PathVariable String id,
                                      @RequestBody EaStateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(estimateAppraisalService.changeState(companyId, actorId, id, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
