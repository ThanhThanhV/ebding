package com.xdp.api;

import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.Document;
import com.xdp.service.DocumentService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/document")
public class DocumentApi extends BaseApi<Document, String> {
    private final DocumentService documentService;

    public DocumentApi(DocumentService service) {
        super(service);
        this.documentService = service;
    }

    @GetMapping(value = "{application}/{refType}/{refId}")
    public ResponseEntity getByRefId(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @PathVariable("application") String application,
                                     @PathVariable("refType") String refType,
                                     @PathVariable("refId") String refId,
                                     Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(documentService.filterByRef(application, refType, refId, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}

