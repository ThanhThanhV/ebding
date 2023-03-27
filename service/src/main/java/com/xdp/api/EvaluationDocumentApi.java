package com.xdp.api;

import com.xdp.bsr.response.BsrResponse;
import com.xdp.command.EvaluationDocumentCommand;
import com.xdp.command.EvaluationDocumentDetailCreateCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EvaluationDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/evaluation-document")
public class EvaluationDocumentApi {
    private final EvaluationDocumentService evaluationDocumentService;

    @PostMapping("/get-evaluation")
    public ResponseEntity getEvaluation(@RequestHeader("cid") Long cid,
                                        @RequestHeader("uid") String uid,
                                        @RequestBody() EvaluationDocumentCommand command) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluation(cid, uid, command));
    }

    @PostMapping("/get-evaluation/finance")
    public ResponseEntity getEvaluationFinance(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @RequestBody() EvaluationDocumentCommand command) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationFinance(cid, uid, command));
    }

    @PostMapping("/get-evaluation/final")
    public ResponseEntity getEvaluationFinal(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @RequestBody() EvaluationDocumentCommand command) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationFinal(cid, uid, command));
    }

    @PostMapping("/{evaluationDocumentId}/create-update")
    public ResponseEntity createOrUpdateEvaluationDetail(@RequestHeader("cid") Long cid,
                                                         @RequestHeader("uid") String uid,
                                                         @RequestBody() EvaluationDocumentDetailCreateCommand command,
                                                         @PathVariable("evaluationDocumentId") String evaluationDocumentId) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.createOrUpdateDetail(cid, uid, command, evaluationDocumentId));
    }

//    @PostMapping("/finance/{biddingCode}/create-update")
//    public ResponseEntity createOrUpdateEvaluationDetailFinance(@RequestHeader("cid") Long cid,
//                                                         @RequestHeader("uid") String uid,
//                                                         @RequestBody() EvaluationDocumentDetailCreateCommand command,
//                                                         @PathVariable("biddingCode") String biddingCode) {
//        return ResponseUtils.handlerSuccess(evaluationDocumentService.createOrUpdateDetailFinance(cid, uid, command, biddingCode));
//    }

    @GetMapping("/get-by-id/{evaluationDocumentId}")
    public ResponseEntity getByEvaluationFormId(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("evaluationDocumentId") String evaluationDocumentId) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationDetail(cid, uid, evaluationDocumentId));
    }

//    @GetMapping("/final/{biddingCode}")
//    public ResponseEntity getByEvaluationFormIdByBiddingCodeFinal(@RequestHeader("cid") Long cid,
//                                                             @RequestHeader("uid") String uid,
//                                                             @RequestParam() String evaluationType,
//                                                             @PathVariable("biddingCode") String biddingCode) {
//        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationDetailFinance(cid, uid, biddingCode, evaluationType));
//    }

    @GetMapping("/final/{biddingCode}")
    public ResponseEntity getByEvaluationFormIdByBiddingCodeFinal(@RequestHeader("cid") Long cid,
                                                                  @RequestHeader("uid") String uid,
                                                                  @RequestParam() String evaluationType,
                                                                  @RequestParam() String vendorCode,
                                                                  @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationDetailFinal(cid, uid, biddingCode, evaluationType, vendorCode));
    }

    @GetMapping("/finance/{biddingCode}")
    public ResponseEntity getByEvaluationFormIdByBiddingCodeFinance(@RequestHeader("cid") Long cid,
                                                                    @RequestHeader("uid") String uid,
                                                                    @RequestParam() String evaluationType,
                                                                    @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationDetailFinance(cid, uid, biddingCode, evaluationType));
    }

    @PostMapping("/complete/{evaluationDocumentId}")
    public ResponseEntity completeEvaluationForm(@RequestHeader("cid") Long cid,
                                                 @RequestHeader("uid") String uid,
                                                 @PathVariable("evaluationDocumentId") String evaluationDocumentId) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.completeEvaluation(cid, uid, evaluationDocumentId));
    }

    @PostMapping("list-bidding")
    public ResponseEntity getByBiddingCode(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @PathVariable("biddingId") String biddingId) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getByListBiddingPass(cid, uid, biddingId));
    }

    @PostMapping("/vendor/{vendorCode}")
    public ResponseEntity getAllByVendor(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @RequestBody() EvaluationDocumentCommand command,
                                         @PathVariable("vendorCode") String vendorCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getAllByVendor(cid, uid, command, vendorCode));
    }

    @GetMapping("/all-vendor/{biddingCode}")
    public ResponseEntity getAllByVendor(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getAllVendor(cid, uid, biddingCode));
    }

    @GetMapping("/all-vendor/result/{biddingCode}")
    public ResponseEntity getAllResultByVendor(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getAllResultByVendor(cid, uid, biddingCode));
    }


    @PutMapping("/change-state/{id}")
    public ResponseEntity changeStateEvaluation(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable(value = "id") String id,
                                                @RequestParam() String state) {
        try {
            return ResponseUtils.handlerSuccess(evaluationDocumentService.changeState(cid, uid, id, state));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }
}
