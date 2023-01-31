package com.xdp.api;

import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EvaluationCriteriaService;
import com.xdp.service.EvaluationTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/evaluation-type")
public class EvaluationTypeApi {
    private final EvaluationTypeService evaluationTypeService;
    private final EvaluationCriteriaService evaluationCriteriaService;

    @GetMapping("/form/{evaluationFormId}/type/{type}")
    public ResponseEntity filterByEvaluationForm(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String actorId,
                                                 @PathVariable String evaluationFormId,
                                                 @PathVariable String type){
        return ResponseUtils.handlerSuccess(evaluationTypeService.findOne(companyId, evaluationFormId, type));
    }

    @GetMapping("/{id}/criteria")
    public ResponseEntity filterCriteriaByEvaluationType(@RequestHeader("cid") Long companyId,
                                                         @RequestHeader("uid") String actorId,
                                                         @PathVariable("id") String evaluationTypeId,
                                                         Pageable pageable){
        return ResponseUtils.handlerSuccess(evaluationCriteriaService.filterByEvaluationType(
                companyId, evaluationTypeId, pageable));
    }
}
