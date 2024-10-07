package com.xdp.api;

import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.EvaluationDocumentProcessService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/evaluation-documen-process")
class EvaluationDocumentProcessApi {

    private final EvaluationDocumentProcessService evaluationDocumentProcessService;

    @PostMapping("/sync-approve")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncApprove(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            evaluationDocumentProcessService.syncApprove(cid, uid, request);
            evaluationDocumentProcessService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                evaluationDocumentProcessService.checkLogError(request.toString() , ex.toString());
            } else {
                evaluationDocumentProcessService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-reject")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncReject(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            evaluationDocumentProcessService.syncReject(cid, uid, request);
            evaluationDocumentProcessService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                evaluationDocumentProcessService.checkLogError(request.toString() , ex.toString());
            } else {
                evaluationDocumentProcessService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);

        }
    }

    @PostMapping("/sync-waiting")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncWaiting(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            evaluationDocumentProcessService.syncWaiting(cid, uid, request);
            evaluationDocumentProcessService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                evaluationDocumentProcessService.checkLogError(request.toString() , ex.toString());
            } else {
                evaluationDocumentProcessService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-cancel")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncCancel(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            evaluationDocumentProcessService.syncCancel(cid, uid, request);
            evaluationDocumentProcessService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                evaluationDocumentProcessService.checkLogError(request.toString() , ex.toString());
            } else {
                evaluationDocumentProcessService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }


}
