package com.xdp.api;

import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.History;
import com.xdp.service.HistoryService;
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
}

