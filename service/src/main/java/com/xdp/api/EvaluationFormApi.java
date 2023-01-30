package com.xdp.api;

import com.xdp.command.EvaluationFormCreateCommand;
import com.xdp.command.EvaluationFormUpdateCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EvaluationFormService;
import lombok.RequiredArgsConstructor;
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

    @GetMapping("/{id}")
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                  @RequestHeader("uid") String actorId,
                                  @PathVariable("id") String id){
        return ResponseUtils.handlerSuccess(evaluationFormService.findOne(companyId, id));
    }
}
