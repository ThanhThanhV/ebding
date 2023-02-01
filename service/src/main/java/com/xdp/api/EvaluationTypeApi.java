package com.xdp.api;

import com.xdp.bsr.response.BsrResponse;
import com.xdp.command.EvaluationTypeCreateCommand;
import com.xdp.command.EvaluationTypeUpdateCommand;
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
                                                 @PathVariable String evaluationId){
        return ResponseUtils.handlerSuccess(evaluationTypeService.findOne(companyId, evaluationFormId, evaluationId));
    }

    @GetMapping("/{id}/criteria")
    public ResponseEntity filterCriteriaByEvaluationType(@RequestHeader("cid") Long companyId,
                                                         @RequestHeader("uid") String actorId,
                                                         @PathVariable("id") String evaluationTypeId,
                                                         Pageable pageable){
        return ResponseUtils.handlerSuccess(evaluationCriteriaService.filterByEvaluationType(
                companyId, evaluationTypeId, pageable));
    }

    @PostMapping
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestBody @Valid EvaluationTypeCreateCommand command){
        try{
            return ResponseUtils.handlerSuccess(evaluationTypeService.create(companyId, actorId, command));
        }catch (Exception ex){
            return BsrResponse.handlerException(ex);
        }
    }

//    DOING
    @PutMapping
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestBody EvaluationTypeUpdateCommand command){
        try{
            return ResponseUtils.handlerSuccess(evaluationTypeService.update(companyId, actorId, command));
        }catch (Exception ex){
            return BsrResponse.handlerException(ex);
        }
    }
}
