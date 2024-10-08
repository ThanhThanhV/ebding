package com.xdp.api;

import com.xdp.command.DocumentActionCommand;
import com.xdp.command.ReceiveEOfficeCommand;
import com.xdp.dto.PolicyAndDeployNoticeDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.Document;
import com.xdp.service.DocumentService;
import com.xdp.service.PolicyAndDeployService;
import com.xdp.service.RequestHistoryService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequestMapping("/request-history")
public class RequestHistoryApi extends BaseApi<Document, String> {
    private final RequestHistoryService requestHistoryService;

    public RequestHistoryApi(RequestHistoryService service) {
        super(service);
        this.requestHistoryService = service;
    }

    @GetMapping(value = "/{refType}/{refId}")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity getByRefId(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @PathVariable("refType") String refType,
                                     @PathVariable("refId") String refId,
                                     Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(requestHistoryService.filterByRef(refType, refId, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}

