package com.xdp.api;

import com.xdp.dto.BiddingEvaluationDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.BiddingEvaluationService;
import com.xdp.utils.constant.EBidPermission;
import com.xdp.utils.enums.EvaluationCriteriaType;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-evaluation-portal")
public class BiddingEvaluationPortalApi {
    private final BiddingEvaluationService biddingEvaluationService;

    //    App dùng cho portal
    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                  @RequestHeader("uid") String actorId,
                                  @PathVariable Long id) {
        return ResponseUtils.handlerSuccess(biddingEvaluationService.detail(companyId, actorId, id));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestBody BiddingEvaluationDto command) {
        try {
            return ResponseUtils.handlerSuccess(biddingEvaluationService.create(companyId, actorId, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable Long id,
                                 @RequestBody BiddingEvaluationDto command) {
        try {
            return ResponseUtils.handlerSuccess(biddingEvaluationService.update(companyId, actorId, id, command,true, false));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
