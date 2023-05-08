package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.EvaluationDocumentCommand;
import com.xdp.command.EvaluationDocumentDetailCreateCommand;
import com.xdp.command.EvaluationDocumentDetailFinanceCreateCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EvaluationDocumentService;
import lombok.RequiredArgsConstructor;
import org.camunda.feel.syntaxtree.In;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/evaluation-document")
public class EvaluationDocumentApi {
    private final EvaluationDocumentService evaluationDocumentService;

    //Lấy thông tin các tiêu chí đối với loại là đánh giá Kĩ thuật
    @PostMapping("/get-evaluation")
    public ResponseEntity getEvaluation(@RequestHeader("cid") Long cid,
                                        @RequestHeader("uid") String uid,
                                        @RequestBody() EvaluationDocumentCommand command) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluation(cid, uid, command));
    }



    //Lấy thông tin các tiêu chí đối với loại là Tổng hợp đánh giá Kĩ thuật
    @PostMapping("/get-evaluation/final")
    public ResponseEntity getEvaluationFinal(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @RequestBody() EvaluationDocumentCommand command) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationFinal(cid, uid, command));
    }

    //Cập nhật hoặc tạo mới chi tiết 1 tiêu chí
    @PostMapping("/{evaluationDocumentId}/create-update")
    public ResponseEntity createOrUpdateEvaluationDetail(@RequestHeader("cid") Long cid,
                                                         @RequestHeader("uid") String uid,
                                                         @RequestBody() EvaluationDocumentDetailCreateCommand command,
                                                         @PathVariable("evaluationDocumentId") String evaluationDocumentId) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.createOrUpdateDetail(cid, uid, command, evaluationDocumentId));
    }

    //
    // ~ ==========>
    // ~ Tài chính
    // ~ Lấy thông tin các tiêu chí đối với loại là Tài chính
    @PostMapping("/get-evaluation/finance")
    public ResponseEntity getEvaluationFinance(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @RequestBody() EvaluationDocumentCommand command) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationFinance(cid, uid, command));
    }

    @PostMapping("/finance/{biddingCode}/create-update")
    public ResponseEntity createOrUpdateEvaluationDetailFinance(@RequestHeader("cid") Long cid,
                                                                @RequestHeader("uid") String uid,
                                                                @RequestBody() EvaluationDocumentDetailFinanceCreateCommand command,
                                                                @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.createOrUpdateDetailFinance(cid, uid, command, biddingCode));
    }

    //Lấy thông tin chi tiết 1 tiêu chí đối với loại là đánh giá Tài chính
    @GetMapping("/finance/{biddingCode}")
    public ResponseEntity getByEvaluationFormIdByBiddingCodeFinance(@RequestHeader("cid") Long cid,
                                                                    @RequestHeader("uid") String uid,
                                                                    @RequestParam() String evaluationType,
                                                                    @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                                    @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationDetailFinance(cid, uid, biddingCode, evaluationType, reOffer));
    }

    @PostMapping("/finance/complete/{biddingCode}")
    public ResponseEntity completeEvaluationFinance(@RequestHeader("cid") Long cid,
                                                    @RequestHeader("uid") String uid,
                                                    @RequestParam() String evaluationType,
                                                    @RequestParam(required = false , defaultValue = "0") String reOffer,
                                                    @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.completeEvaluationFinance(cid, uid, biddingCode, evaluationType, reOffer));
    }

    //Lấy thông tin chi tiết 1 tiêu chí đối với loại là đánh giá Kĩ thuật
    @GetMapping("/get-by-id/{evaluationDocumentId}")
    public ResponseEntity getByEvaluationFormId(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("evaluationDocumentId") String evaluationDocumentId) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationDetail(cid, uid, evaluationDocumentId));
    }

    //Lấy thông tin chi tiết 1 tiêu chí đối với loại là Tổng họp đánh giá
    @GetMapping("/final/{biddingCode}")
    public ResponseEntity getByEvaluationFormIdByBiddingCodeFinal(@RequestHeader("cid") Long cid,
                                                                  @RequestHeader("uid") String uid,
                                                                  @RequestParam() String evaluationType,
                                                                  @RequestParam() String vendorCode,
                                                                  @RequestParam() String partCode,
                                                                  @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationDetailFinal(cid, uid, biddingCode, evaluationType, vendorCode, partCode));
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
                                               @RequestParam String evaluationType,
                                               @RequestParam String type,
                                               @RequestParam(required = false, defaultValue = "0") String result,
                                               @RequestParam(required = false, defaultValue = "0") String reOffer,
                                               @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getAllResultByBiddingCode(cid, uid, biddingCode, type, evaluationType, reOffer, result));
    }

    @GetMapping("/check")
    public ResponseEntity checkVendor(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @RequestParam String biddingCode,
                                      @RequestParam String evaluationType) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.checkVendor(cid, uid, biddingCode, evaluationType));
    }

    @GetMapping("/bidding/done")
    public ResponseEntity getAllBiddingDone(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @RequestParam String vendorSelectionMethod,
                                            @RequestParam(required = false, defaultValue = "0") String reOffer,
                                            @RequestParam String type,
                                            @RequestParam(required = false) String query) {
        try {
            return ResponseUtils.handlerSuccess(evaluationDocumentService.getAllBiddingDone(cid, uid, vendorSelectionMethod, type, reOffer, query));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/all-evaluation/{biddingCode}")
    public ResponseEntity getAllEvaluation(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @RequestParam String type,
                                           @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getAllEvaluation(cid, uid, biddingCode, type));
    }


    @GetMapping("/final/result/{biddingCode}")
    public ResponseEntity getResult(@RequestHeader("cid") Long cid,
                                    @RequestHeader("uid") String uid,
                                    @PathVariable(value = "biddingCode") String biddingCode) {
        try {
            return ResponseUtils.handlerSuccess(evaluationDocumentService.getByBiddingCode(cid, uid, biddingCode));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/send")
    public ResponseEntity sendNegotiation(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @RequestParam List<String> evaluationDocumentId) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.sendNegotiation(cid, uid, evaluationDocumentId));
    }

    @PutMapping("/change-state/{id}")
    public ResponseEntity changeStateEvaluation(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable(value = "id") String id,
                                                @RequestParam() String state) {
        try {
            return ResponseUtils.handlerSuccess(evaluationDocumentService.changeState(cid, uid, id, state));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
