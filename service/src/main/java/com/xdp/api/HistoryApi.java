package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.History;
import com.xdp.service.HistoryService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/history")
public class HistoryApi extends BaseApi<History, String> {
    private final HistoryService historyService;

    public HistoryApi(HistoryService service) {
        super(service);
        this.historyService = service;
    }

    @GetMapping(value = "/{refType}/{refId}")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity getByRefId(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @PathVariable("refType") String refType,
                                     @PathVariable("refId") String refId,
                                     Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(historyService.filterByRef(refType, refId, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/history-tables")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity history(@RequestHeader("cid") Long companyId,
                                            @RequestParam(required = false) String parentRef,
                                            @RequestParam(required = false) String refId,
                                            @RequestParam(required = false) String refType,
                                            Pageable pageable
    ) {
        try {
            return ResponseUtils.handlerSuccess(historyService.history(companyId, parentRef,refId,refType, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
