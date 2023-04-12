package com.xdp.api;

import com.xdp.bsr.response.BsrResponse;
import com.xdp.command.EvaluationTypeCreateCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EvaluationCriteriaService;
import com.xdp.service.EvaluationTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/evaluation-type")
public class EvaluationTypeApi {
    private final EvaluationTypeService evaluationTypeService;
    private final EvaluationCriteriaService evaluationCriteriaService;

    @GetMapping("/form/{evaluationFormId}/type/{evaluationId}")
    public ResponseEntity filterByEvaluationForm(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String actorId,
                                                 @PathVariable String evaluationFormId,
                                                 @PathVariable String evaluationId) {
        return ResponseUtils.handlerSuccess(evaluationTypeService.findOne(companyId, evaluationFormId, evaluationId));
    }

    @GetMapping("/{id}/criteria")
    public ResponseEntity filterCriteriaByEvaluationType(@RequestHeader("cid") Long companyId,
                                                         @RequestHeader("uid") String actorId,
                                                         @PathVariable("id") String evaluationTypeId,
                                                         Pageable pageable) {
        return ResponseUtils.handlerSuccess(evaluationCriteriaService.filterByEvaluationType(
                companyId, evaluationTypeId, pageable));
    }

    @GetMapping("/form/{evaluationFormId}/type/{evaluationId}/general")
    public ResponseEntity filterGeneralByEvaluationForm(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String actorId,
                                                 @PathVariable String evaluationFormId,
                                                 @PathVariable String evaluationId,
                                                 Pageable pageable) {
        return ResponseUtils.handlerSuccess(evaluationTypeService.findGeneralEvaluationType
                (companyId, evaluationFormId, evaluationId, pageable));
    }

    @PostMapping
    public ResponseEntity createOrUpdate(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @RequestBody @Valid EvaluationTypeCreateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(evaluationTypeService.createOrUpdate(companyId, actorId, command));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    @GetMapping("/bidding/{biddingCode}")
    public ResponseEntity filterEvaluationFormByBidding(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String actorId,
                                                 @PathVariable String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationTypeService.findOneByBidding(companyId, biddingCode));
    }

    @GetMapping("/form/{evaluationFormId}/type/{evaluationId}/preview")
    public ResponseEntity previewEvaluationType(@RequestHeader("cid") Long companyId,
                                                @RequestHeader("uid") String actorId,
                                                @PathVariable String evaluationFormId,
                                                @PathVariable String evaluationId,
                                                Pageable pageable){
        return ResponseUtils.handlerSuccess(evaluationTypeService.previewEvaluationType(companyId, evaluationFormId, evaluationId, pageable));
    }
}
