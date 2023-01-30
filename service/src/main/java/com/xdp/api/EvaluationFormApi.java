package com.xdp.api;

import com.xdp.bsr.response.BsrResponse;
import com.xdp.command.EvaluationFormCreateCommand;
import com.xdp.command.EvaluationFormUpdateCommand;
import com.xdp.command.EvaluationFormCriteria;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EvaluationFormService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/evaluation-form")
public class EvaluationFormApi {
    private final EvaluationFormService evaluationFormService;

    @PostMapping
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestBody @Valid EvaluationFormCreateCommand command) {
        return ResponseUtils.handlerSuccess(evaluationFormService.create(companyId, actorId, command));
    }

    @PutMapping("/{id}")
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable("id") String id,
                                 @RequestBody @Valid EvaluationFormUpdateCommand command) {
        return ResponseUtils.handlerSuccess(evaluationFormService.update(companyId, actorId, id, command));
    }

    //API filter get list
    @PostMapping("/filter")
    public ResponseEntity filterBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @RequestBody EvaluationFormCriteria filter,
                                                @RequestParam String letter,
                                                Pageable pageable) {

        try {
            return ResponseUtils.handlerSuccess(evaluationFormService.filterEvaluationForm(cid, uid, filter, letter, pageable));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    //API get one
    @PostMapping("/get-by-id/{id}")
    public ResponseEntity getOneBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(evaluationFormService.getOneEvaluationForm(cid, uid, id));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }
}
