package com.xdp.api;

import com.xdp.command.*;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.Document;
import com.xdp.service.DocumentService;
import com.xdp.service.PolicyAndDeployService;
import com.xdp.utils.constant.EBidPermission;
import com.xdp.utils.enums.FromSourceEnum;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/document")
public class DocumentApi extends BaseApi<Document, String> {
    private final DocumentService documentService;

    public DocumentApi(DocumentService service) {
        super(service);
        this.documentService = service;
    }

    @PostMapping(value = "/update-or-create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateOrCreate(@RequestHeader("uid") String userId,
                                         @RequestHeader("cid") Long companyId,
                                         @RequestBody byte[] payload) {
        try {
            return ResponseUtils.handlerSuccess(documentService.updateOrCreate(payload, userId, companyId), this.defaultDto);
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @PostMapping(value = "/submit-for-sign")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.TO_SIGN, EBidPermission.ADMIN})
    public ResponseEntity submitForSign(@RequestHeader("cid") Long cid,
                                        @RequestHeader("uid") String uid,
                                        @RequestBody DocumentActionCommandV2 cmd) {
        try {
            return ResponseUtils.handlerSuccess(documentService.submitDocumentSign(cid, uid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/submit-for-signs")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.TO_SIGN, EBidPermission.ADMIN})
    public ResponseEntity submitForSigns(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @RequestBody List<DocumentActionCommandV2> cmd) {
        try {
            return ResponseUtils.handlerSuccess(documentService.submitDocumentSigns(cid, uid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/sync-state-document/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity syncStateDocument(@RequestHeader("cid") Long companyId,
                                            @RequestHeader("uid") String userId,
                                            @PathVariable("id") String id) {
        try {
            return ResponseUtils.handlerSuccess(documentService.syncStateDocument(companyId, userId, id));
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @GetMapping(value = "/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter2(@RequestHeader("cid") Long companyId,
                                  @RequestHeader("uid") String userId,
                                  @RequestParam Map<String, Object> filter,
                                  Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(documentService.filter2(companyId, userId, filter, pageable));
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @GetMapping(value = "/{refType}/{refId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByRefId(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @PathVariable("refType") String refType,
                                     @PathVariable("refId") String refId,
                                     @RequestParam(required = false) String createBy,
                                     Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(documentService.filterByRef(cid, uid, refType, refId, createBy, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "doc/{refType}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByRefIds(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @PathVariable("refType") String refType,
                                      @RequestParam(required = false) String refId,
                                      @RequestParam(required = false) String isCreated,
                                      @RequestParam(required = false) String biddingPackageCode,
                                      @RequestParam(required = false) String createBy,
                                      Pageable pageable) {
        try {
            boolean isCreatedBool = isCreated != null && isCreated.equalsIgnoreCase("true");
            return ResponseUtils.handlerSuccess(documentService.filterByRefs(cid, uid, refType, refId, createBy, biddingPackageCode, isCreatedBool, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "doc/biddingEvaluation/{refType}/{refId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDocumentForBiddingEvaluation(@RequestHeader("cid") Long cid,
                                                          @RequestHeader("uid") String uid,
                                                          @PathVariable("refType") String refType,
                                                          @PathVariable("refId") String refId, Pageable pageable,
                                                          @RequestParam(required = true) List<String> docTypes) {
        try {
            return ResponseUtils.handlerSuccess(documentService.filterForBiddingEvaluation(refId, docTypes));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/history/{refType}/{refId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity historyFilterByRef(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @PathVariable("refType") String refType,
                                             @PathVariable("refId") String refId,
                                             @RequestParam(required = false) String createBy,
                                             Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(documentService.historyFilterByRef(cid, uid, refType, refId, createBy, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/{refType}/{refId}/signed")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getSignedByRefId(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @PathVariable("refType") String refType,
                                           @PathVariable("refId") String refId,
                                           @RequestParam(required = false) String contentType,
                                           @RequestParam(required = false) String contentId,
                                           Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(documentService.filterSignedByRef(refType, refId, contentType, contentId, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/sign")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.TO_SIGN, EBidPermission.ADMIN})
    public ResponseEntity sign(@RequestHeader("cid") Long cid,
                               @RequestHeader("uid") String uid,
                               @RequestBody DocumentActionCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(documentService.sign(cid, uid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/receive-eoffice")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity receiveEO(@RequestHeader("cid") Long cid,
                                    @RequestHeader("uid") String uid,
                                    @RequestBody ReceiveEOfficeCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(documentService.receiveEOffice(cid, uid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/decode-secret/{id}")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity updateOrCreate(@RequestHeader("uid") String userId,
                                         @RequestHeader("cid") Long companyId,
                                         @PathVariable("id") String id) {
        try {
            return ResponseUtils.handlerSuccess(documentService.decodeSecret(companyId, userId, id), this.defaultDto);
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @PostMapping(value = "/{refType}/{refId}/exist")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity postCheckExist(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @PathVariable("refType") String refType,
                                         @PathVariable("refId") String refId,
                                         @RequestParam(required = false) String createBy,
                                         @RequestBody DocumentCheckExistCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(documentService.checkExist(cid, uid, refType, refId, cmd, createBy));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/tracking/{id}")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity postTracking(@RequestHeader("cid") Long cid,
                                       @RequestHeader("uid") String uid,
                                       @PathVariable("id") String id,
                                       @RequestBody Object payload) {
        try {
            String source = FromSourceEnum.ADMIN.getValue();
            return ResponseUtils.handlerSuccess(documentService.trackingDownload(cid, uid, id, payload, source));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/tracking/history")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity postTracking(@RequestHeader("cid") Long cid,
                                       @RequestHeader("uid") String uid,
                                       @RequestBody DocumentTrackingHistoryCommand payload) {
        try {
            return ResponseUtils.handlerSuccess(documentService.trackingHistory(cid, uid, payload));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/test/event/async")
    public ResponseEntity eventAsync(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid) {
        try {
            return ResponseUtils.handlerSuccess(documentService.eventAsync(cid, uid));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/public/{id}")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity putPublic(@RequestHeader("cid") Long cid,
                                    @RequestHeader("uid") String uid,
                                    @PathVariable("id") String id,
                                    @RequestBody HashMap<String, Object> payload) {
        try {
            return ResponseUtils.handlerSuccess(documentService.putPublic(cid, uid, id, payload));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}

