package com.xdp.api;

import com.xdp.command.EvaluationFormV2Command;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EvaluationFormV2Service;
import com.xdp.utils.constant.EBidPermission;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/evaluation-form-v2")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EvaluationFormV2Api {
    EvaluationFormV2Service evaluationFormV2Service;

    @GetMapping("/{id}")
    @ActionMapping
    public ResponseEntity<?> getDetailById(@RequestHeader("cid") Long cid,
                                           @PathVariable("id") String id) {
        try {
            return ResponseUtils.handlerSuccess(evaluationFormV2Service.getDetailByEvaluationFormV2Id(cid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    // Lấy bộ tiêu chí theo gói thầu
    @GetMapping("/get-by-bidding-code/{id}")
    @ActionMapping
    public ResponseEntity<?> getEvaluationFormByBiddingCode(@RequestHeader("cid") Long cid,
                                                            @PathVariable("id") String biddingCode) {
        try {
            return ResponseUtils.handlerSuccess(evaluationFormV2Service.getByBiddingCode(cid, biddingCode));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping
    @ActionMapping(action = {EBidPermission.UPDATE})
    public ResponseEntity<?> update(@RequestHeader("cid") Long cid,
                                    @RequestHeader("uid") String uid,
                                    @RequestBody EvaluationFormV2Command cmd) {
        try {
            return ResponseUtils.handlerSuccess(evaluationFormV2Service.update(cid, uid, cmd));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

}
