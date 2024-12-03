package com.xdp.api;

import com.xdp.dto.EvaluationCriteriaDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.EvaluationTypeCreateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EvaluationCriteriaService;
import com.xdp.service.EvaluationTypeService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/evaluation-type")
public class EvaluationTypeApi {
    private final EvaluationTypeService evaluationTypeService;
    private final EvaluationCriteriaService evaluationCriteriaService;

    @GetMapping("/form/{evaluationFormId}/type/{evaluationId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterByEvaluationForm(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String actorId,
                                                 @PathVariable String evaluationFormId,
                                                 @PathVariable String evaluationId) {
        return ResponseUtils.handlerSuccess(evaluationTypeService.findOne(companyId, evaluationFormId, evaluationId));
    }

    @GetMapping("/{id}/criteria")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterCriteriaByEvaluationType(@RequestHeader("cid") Long companyId,
                                                         @RequestHeader("uid") String actorId,
                                                         @PathVariable("id") String evaluationTypeId,
                                                         Pageable pageable) {
        return ResponseUtils.handlerSuccess(evaluationCriteriaService.filterByEvaluationType(
                companyId, evaluationTypeId, pageable));
    }

    @PutMapping
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody List<EvaluationCriteriaDto> request){
        return ResponseUtils.handlerSuccess(evaluationCriteriaService.update(companyId,userId,request));
    }

    @GetMapping("/form/{evaluationFormId}/type/{evaluationId}/general")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterGeneralByEvaluationForm(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String actorId,
                                                 @PathVariable String evaluationFormId,
                                                 @PathVariable String evaluationId,
                                                 Pageable pageable) {
        return ResponseUtils.handlerSuccess(evaluationTypeService.findGeneralEvaluationType
                (companyId, evaluationFormId, evaluationId, pageable));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity createOrUpdate(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @RequestBody @Valid EvaluationTypeCreateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(evaluationTypeService.createOrUpdate(companyId, actorId, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/bidding/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterEvaluationFormByBidding(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String actorId,
                                                 @PathVariable String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationTypeService.findOneByBidding(companyId, biddingCode));
    }

    @GetMapping("/{id}/preview-criteria")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity previewEvaluationType(@RequestHeader("cid") Long companyId,
                                                @RequestHeader("uid") String actorId,
                                                @PathVariable String id,
                                                Pageable pageable){
        return ResponseUtils.handlerSuccess(evaluationTypeService.previewEvaluationType(companyId, id, pageable));
    }
}
