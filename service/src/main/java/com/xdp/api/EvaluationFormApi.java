package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.EvaluationFormCreateCommand;
import com.xdp.command.EvaluationFormCriteria;
import com.xdp.command.EvaluationFormStateCommand;
import com.xdp.command.EvaluationFormUpdateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.EvaluationForm;
import com.xdp.service.EvaluationFormService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/evaluation-form")
public class EvaluationFormApi extends BaseApi<EvaluationForm, String> {
    private final EvaluationFormService evaluationFormService;

    public EvaluationFormApi(EvaluationFormService service) {
        super(service);
        this.evaluationFormService = service;
    }

    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestBody @Valid EvaluationFormCreateCommand command) {
        return ResponseUtils.handlerSuccess(evaluationFormService.create(companyId, actorId, command));
    }

    @PutMapping("/{id}/update")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable("id") String id,
                                 @RequestBody @Valid EvaluationFormUpdateCommand command) {
        return ResponseUtils.handlerSuccess(evaluationFormService.update(companyId, actorId, id, command));
    }

    //API filter get list
    @PostMapping("/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @RequestBody(required = false) EvaluationFormCriteria filter,
                                                @RequestParam(required = false) String letter,
                                                Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(evaluationFormService.filterEvaluationForm(cid, uid, filter, letter, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API get one
    @GetMapping("/get-by-id/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getOneBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(evaluationFormService.getOneEvaluationForm(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/change-state/bidding-document/{biddingPackageCode}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId,
                                      @RequestHeader("uid") String actorId,
                                      @PathVariable("biddingPackageCode") String biddingPackageCode,
                                      @RequestBody EvaluationFormStateCommand command) {
        return ResponseUtils.handlerSuccess(evaluationFormService.changeState(companyId, actorId, biddingPackageCode, command.getNextState()));
    }

    @GetMapping("/bidding-package/{biddingPackageCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findByBiddingPackage(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String actorId,
                                               @PathVariable("biddingPackageCode") String biddingPackageCode){
        return ResponseUtils.handlerSuccess(evaluationFormService.findByBiddingPackage(companyId, biddingPackageCode));
    }

    @GetMapping("/{id}/general-info")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getGeneralInfo(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(evaluationFormService.findGeneralInfo(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("code/{biddingCode}/general-info")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getGeneralInfoByBiddingCode(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("biddingCode") String biddingCode) {

        try {
            return ResponseUtils.handlerSuccess(evaluationFormService.findGeneralInfoByCode(cid, uid, biddingCode));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
