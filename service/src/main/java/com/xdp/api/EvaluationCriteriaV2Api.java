package com.xdp.api;

import com.xdp.command.EvaluationCriteriaV2Command;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EvaluationCriteriaV2Service;
import com.xdp.utils.constant.EBidPermission;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/evaluation-criteria-v2")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EvaluationCriteriaV2Api {
    EvaluationCriteriaV2Service evaluationCriteriaV2Service;

    @PutMapping
    @ActionMapping(action = {EBidPermission.UPDATE})
    public ResponseEntity<?> update(@RequestHeader("cid") Long cid,
                                    @RequestHeader("uid") String uid,
                                    @RequestParam String evaluationTypeId,
                                    @RequestBody List<EvaluationCriteriaV2Command> cmd) {
        try {
            return ResponseUtils.handlerSuccess(evaluationCriteriaV2Service.update(cid, uid,evaluationTypeId, cmd));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
