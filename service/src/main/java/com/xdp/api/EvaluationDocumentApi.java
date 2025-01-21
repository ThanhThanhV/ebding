package com.xdp.api;

import com.xdp.command.EvaluationDocumentCommand;
import com.xdp.command.EvaluationDocumentDetailCreateCommand;
import com.xdp.command.EvaluationDocumentDetailFinanceCreateCommand;
import com.xdp.dto.EvaluationDocumentFromBiddingDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.EvaluationDocumentService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/evaluation-document")
public class EvaluationDocumentApi {
    private final EvaluationDocumentService evaluationDocumentService;

    //Lấy thông tin các tiêu chí đối với loại là đánh giá Kĩ thuật
    @PostMapping("/get-evaluation")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity getEvaluation(@RequestHeader("cid") Long cid,
                                        @RequestHeader("uid") String uid,
                                        @RequestBody() EvaluationDocumentCommand command) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluation(cid, uid, command));
    }


    //Lấy thông tin các tiêu chí đối với loại là Tổng hợp đánh giá Kĩ thuật
    @PostMapping("/get-evaluation/final")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity getEvaluationFinal(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @RequestParam(required = false) String versionBidding,
                                             @RequestBody() EvaluationDocumentCommand command) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationFinal(cid, uid, command));
    }

    //Cập nhật hoặc tạo mới chi tiết 1 tiêu chí
    @PostMapping("/{evaluationDocumentId}/create-update")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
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
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity getEvaluationFinance(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @RequestBody() EvaluationDocumentCommand command,
                                               @RequestParam(required = false, defaultValue = "0") String reOffer) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationFinance(cid, uid, command, reOffer));
    }

    @PostMapping("/finance/{biddingCode}/create-update")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createOrUpdateEvaluationDetailFinance(@RequestHeader("cid") Long cid,
                                                                @RequestHeader("uid") String uid,
                                                                @RequestBody() EvaluationDocumentDetailFinanceCreateCommand command,
                                                                @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.createOrUpdateDetailFinance(cid, uid, command, biddingCode));
    }

    //Lấy thông tin chi tiết 1 tiêu chí đối với loại là đánh giá Tài chính
    @GetMapping("/finance/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByEvaluationFormIdByBiddingCodeFinance(@RequestHeader("cid") Long cid,
                                                                    @RequestHeader("uid") String uid,
                                                                    @RequestParam() String evaluationType,
                                                                    @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                                    @RequestParam(required = false) Integer task,
                                                                    @RequestParam(required = false, defaultValue = "0") String employeeId,
                                                                    @RequestParam(required = false, defaultValue = "false") Boolean finalEvaluation,
                                                                    @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationDetailFinance(cid, uid, biddingCode, evaluationType, reOffer, task, employeeId, finalEvaluation));
    }

    @PostMapping("/finance/complete/{biddingCode}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity completeEvaluationFinance(@RequestHeader("cid") Long cid,
                                                    @RequestHeader("uid") String uid,
                                                    @RequestParam() String evaluationType,
                                                    @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                    @RequestParam(required = false, defaultValue = "0") String employeeId,
                                                    @RequestParam(required = false, defaultValue = "false") Boolean finalEvaluation,
                                                    @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.completeEvaluationFinance(cid, uid, biddingCode, evaluationType, reOffer, employeeId, finalEvaluation));
    }

    //Lấy thông tin chi tiết 1 tiêu chí đối với loại là đánh giá Kĩ thuật
    @GetMapping("/get-by-id/{evaluationDocumentId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByEvaluationFormId(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("evaluationDocumentId") String evaluationDocumentId) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationDetail(cid, uid, evaluationDocumentId));
    }

    //Lay thong tin chi tiet 1 tieu chi doi voi loai la tong hop danh gia
    @GetMapping("/final/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity getByEvaluationFormIdByBiddingCodeFinal(@RequestHeader("cid") Long cid,
                                                                  @RequestHeader("uid") String uid,
                                                                  @RequestParam() String evaluationType,
                                                                  @RequestParam() String evaluationId,
                                                                  @RequestParam() String vendorCode,
                                                                  @RequestParam() String partCode,
                                                                  @RequestParam(required = false) String versionBidding,

                                                                  @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getEvaluationDetailFinal(cid, uid, biddingCode, evaluationType,evaluationId, vendorCode, partCode, versionBidding));
    }


    @PostMapping("/complete/{evaluationDocumentId}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity completeEvaluationForm(@RequestHeader("cid") Long cid,
                                                 @RequestHeader("uid") String uid,
                                                 @PathVariable("evaluationDocumentId") String evaluationDocumentId) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.completeEvaluation(cid, uid, evaluationDocumentId));
    }


    @PostMapping("list-bidding")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByBiddingCode(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @PathVariable("biddingId") String biddingId) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getByListBiddingPass(cid, uid, biddingId));
    }

    @PostMapping("/vendor/{vendorCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity getAllByVendor(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @RequestBody() EvaluationDocumentCommand command,
                                         @PathVariable("vendorCode") String vendorCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getAllByVendor(cid, uid, command, vendorCode));
    }

    @GetMapping("/all-vendor/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAllByVendor(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getAllVendor(cid, uid, biddingCode));
    }

    @GetMapping("/all-vendor/result/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAllResultByVendor(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @RequestParam(required = false) String evaluationType,
                                               @RequestParam(required = false) String type,
                                               @RequestParam(required = false, defaultValue = "0") String result,
                                               @RequestParam(required = false, defaultValue = "0") String reOffer,
                                               @RequestParam(required = false, defaultValue = "0") String biddingVersion,
                                               @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getAllResultByBiddingCode(cid, uid, biddingCode, type, evaluationType, reOffer, result, biddingVersion, true));
    }

    @GetMapping("/all-vendor/result/{biddingCode}/general")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAllResultGeneralOfVendors(@RequestHeader("cid") Long cid,
                                                       @RequestHeader("uid") String uid,
                                                       @RequestParam String evaluationType,
                                                       @RequestParam String type,
                                                       @RequestParam(required = false, defaultValue = "0") String result,
                                                       @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                       @RequestParam(required = false, defaultValue = "0") String biddingVersion,
                                                       @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.findAllResultGeneral(cid, uid, biddingCode, type, evaluationType, reOffer, result, biddingVersion));
    }

    @GetMapping("/check")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity checkVendor(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @RequestParam String biddingCode,
                                      @RequestParam String evaluationType) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.checkVendor(cid, uid, biddingCode, evaluationType));
    }

    @GetMapping("/bidding/done")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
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
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAllEvaluation(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @RequestParam String type,
                                           @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getAllEvaluation(cid, uid, biddingCode, type));
    }


    @GetMapping("/final/result/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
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
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity sendNegotiation(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @RequestParam List<Long> evaluationDocumentId) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.sendNegotiation(cid, uid, evaluationDocumentId));
    }

    @PutMapping("/change-state/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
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

    @GetMapping("/version/tech/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getVersionTech(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @PathVariable("biddingCode") String biddingCode,
                                         @RequestParam String employeeId,
                                         @RequestParam String vendorCode,
                                         @RequestParam String evaluationType) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getVersionTech(cid, uid, biddingCode, employeeId, vendorCode, evaluationType));
    }

    @GetMapping("/version/final/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getVersionTech(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getVersionFinal(cid, uid, biddingCode));
    }

    @GetMapping("/version/finance/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getVersionTech(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @RequestParam String evaluationType,
                                         @RequestParam(required = false, defaultValue = "0") String reOffer,
                                         @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.getVersionFinance(cid, uid, biddingCode, evaluationType, reOffer));
    }

    @GetMapping("/check/estimate-cost/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity checkEstimateCost(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @RequestParam(required = false, defaultValue = "0") String reOffer,
                                            @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.checkOverEstimateCost(cid, uid, biddingCode, reOffer, true));
    }

    @GetMapping("/test-cancel/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity testCancel(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.testCancel(cid, uid, biddingCode));
    }

    @GetMapping("/estimate-cost/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity returnCheckOverEstimateCost(@RequestHeader("cid") Long cid,
                                                      @RequestHeader("uid") String uid,
                                                      @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                      @RequestParam(required = false, defaultValue = "false") boolean finalEvaluation,
                                                      @RequestParam(required = false, defaultValue = "false") String employeeId,
                                                      @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.returnCheckOverEstimateCost(cid, uid, biddingCode, reOffer, finalEvaluation, employeeId));
    }

    @GetMapping("/employee/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity employeeEvaluation(@RequestHeader("cid") Long cid,
                                                      @RequestHeader("uid") String uid,
                                                      @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                      @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(evaluationDocumentService.employeeEvaluation(cid, uid, biddingCode, reOffer));
    }

    @PostMapping("/create-from-send-email")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity createFromSendEmail(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody EvaluationDocumentFromBiddingDto request) {
        try {
            evaluationDocumentService.createWhenSendEmail(request, cid, uid);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
