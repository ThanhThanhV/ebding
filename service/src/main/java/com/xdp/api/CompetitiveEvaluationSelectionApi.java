package com.xdp.api;

import com.xdp.dto.CompetitiveEvaluationDto;

import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.CompetitiveEvaluationSelectionService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/competitive-evaluation-selection")
public class CompetitiveEvaluationSelectionApi {
    private final CompetitiveEvaluationSelectionService service;

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody CompetitiveEvaluationDto.SelectionItem dto) {
        try {
            return ResponseUtils.handlerSuccess(service.byPackageAndVendor(cid, dto));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }
}
