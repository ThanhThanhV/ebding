package com.xdp.api;

import com.xdp.bsr.response.BsrResponse;
import com.xdp.dto.FilterBiddingDocumentDto;
import com.xdp.dto.FilterEvaluationFormDto;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.EvaluationForm;
import com.xdp.service.EvaluationFormService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/evaluation-form")
public class EvaluationFormApi extends BaseApi<EvaluationForm, String> {

    private final EvaluationFormService evaluationFormService;

    public EvaluationFormApi(EvaluationFormService service) {
        super(service);
        this.evaluationFormService = service;
    }

    //API filter get list
    @PostMapping("/filter")
    public ResponseEntity filterBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @RequestBody FilterEvaluationFormDto filter,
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
