package com.xdp.api;

import com.xdp.dto.CompetitiveEvaluationDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.CompetitiveEvaluationService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/competitive-evaluation")
public class CompetitiveEvaluationApi {

    private final CompetitiveEvaluationService service;

    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestParam(required = false) String query,
                                 @RequestParam(required = false) String biddingPackageCode,
                                 @RequestParam(required = false) String fromDate,
                                 @RequestParam(required = false) String toDate,
                                 Pageable pageable) {
        return ResponseUtils.handlerSuccess(service.filter(cid, query, biddingPackageCode, fromDate, toDate, pageable));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long cid,
                                  @RequestHeader("uid") String uid,
                                  @PathVariable Long id) {
        return ResponseUtils.handlerSuccess(service.findOne(cid, id));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody CompetitiveEvaluationDto dto) {
        try {
            return ResponseUtils.handlerSuccess(service.create(cid, uid, dto));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @PathVariable Long id,
                                 @RequestBody CompetitiveEvaluationDto dto) {
        try {
            return ResponseUtils.handlerSuccess(service.update(cid, uid, id, dto));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }
}
