package com.xdp.api;

import com.xdp.command.DocumentCheckExistCommand;
import com.xdp.command.RegistryBiddingPackageCommand;
import com.xdp.command.SubmitBiddingPackageDocumentCommand;
import com.xdp.dto.FilterTenderNoticeDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.CallMdService;
import com.xdp.service.PortalService;
import com.xdp.utils.StringUtils;
import com.xdp.utils.constant.EBidPermission;
import com.xdp.utils.enums.FromSourceEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/portal")
public class PortalApi {
    private final PortalService portalService;
    private final CallMdService callMdService;

    @PostMapping(value = "/registry")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity registryBiddingPackage(@RequestHeader(name = "cid", required = false) Long cid,
                                                 @RequestHeader(name = "uid", required = false) String uid,
                                                 @RequestBody @Valid RegistryBiddingPackageCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(portalService.registryBiddingPackage(cid, uid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    // danh sách gói thầu tham gia, quan tâm, ..
    @PostMapping(value = "/bidding-package")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getBiddingPackage(@RequestHeader("cid") Long cid,
                                            @RequestHeader(name = "uid", required = false) String uid,
                                            @RequestBody(required = false) Map<String, Object> request,
                                            Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(portalService.getBiddingPackage(cid, uid, request, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/bidding-package-by-vendor-code")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getBiddingPackageByVendorCode(@RequestHeader("cid") Long cid,
                                                        @RequestHeader(name = "uid", required = false) String uid,
                                                        @RequestBody(required = false) Map<String, Object> request,
                                                        Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(portalService.getBiddingPackageByVendorCode(cid, uid, request, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/vendor/get-by-user/{userId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getVendorByUser(@RequestHeader("cid") Long cid,
                                          @RequestHeader(name = "uid", required = false) String uid,
                                          @PathVariable("userId") String portalUserId) {
        try {
            return ResponseUtils.handlerSuccess(portalService.getVendorByUser(cid, uid, portalUserId));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/documents/{refType}/{refId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDocuments(@RequestHeader("cid") Long cid,
                                       @RequestHeader(name = "uid", required = false) String uid,
                                       @PathVariable("refType") String refType,
                                       @PathVariable("refId") String refId) {
        try {
            return ResponseUtils.handlerSuccess(portalService.getDocuments(cid, uid, refType, refId));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/submit-bidding-package")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity submitBiddingPackageDocument(@RequestHeader(name = "cid", required = false) Long cid,
                                                       @RequestHeader(name = "uid", required = false) String uid,
                                                       @RequestBody @Valid SubmitBiddingPackageDocumentCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(portalService.submitBiddingPackageDocument(cid, uid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/cancel-submit")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity cancelBiddingPackageDocument(@RequestHeader(name = "cid", required = false) Long cid,
                                                       @RequestHeader(name = "uid", required = false) String uid,
                                                       @RequestBody @Valid SubmitBiddingPackageDocumentCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(portalService.cancelBiddingPackageDocument(cid, uid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/documents/submited")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDocumentSubmits(
            @RequestHeader("cid") Long cid,
            @RequestHeader(name = "uid", required = false) String uid,
            @RequestParam String refType,                        // vẫn bắt buộc
            @RequestParam(required = false) String refId,         // tùy chọn
            @RequestParam(required = false) String vendorCode,    // tùy chọn
            @RequestParam(required = false) String createBy,      // tùy chọn
            @RequestParam(required = false) List<String> docTypes // tùy chọn (nếu muốn)
    ) {
        try {
            if (StringUtils.isBlank(refId)) {
                return ResponseUtils.handlerSuccess("Missing refId");
            }
            return ResponseUtils.handlerSuccess(
                    portalService.getDocumentSubmits(cid, uid, refType, refId, vendorCode, createBy, docTypes)
            );
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }


    @PostMapping(value = "/documents/tracking/{id}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})

    public ResponseEntity postTracking(@RequestHeader("cid") Long cid,
                                       @RequestHeader(name = "uid", required = false) String uid,
                                       @PathVariable("id") String id,
                                       @RequestBody Object payload) {
        try {
            return ResponseUtils.handlerSuccess(portalService.trackingDownload(cid, uid, id, payload));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/document/update-or-create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateOrCreate(@RequestHeader("uid") String userId,
                                         @RequestHeader("cid") Long companyId,
                                         @RequestBody byte[] payload,
                                         @RequestParam(value = "createBy", required = false) String createBy) {
        try {
            return ResponseUtils.handlerSuccess(portalService.updateOrCreate(companyId, userId, payload, createBy));
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @GetMapping(value = "/user-guide")
    @ActionMapping(action = {EBidPermission.SELF_CHECK})
    public ResponseEntity userGuide(@RequestHeader(name = "cid", required = false) Long cid,
                                    @RequestHeader(name = "uid", required = false) String uid) {
        try {
            return ResponseUtils.handlerSuccess(portalService.userGuide(cid, uid));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/tender-notice/filter")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity filterTenderNoticePortal(@RequestHeader(value = "cid", required = false) String cid,
                                                   @RequestHeader(value = "uid", required = false) String uid,
                                                   @RequestBody FilterTenderNoticeDto filter,
                                                   @RequestParam(required = false) String letter,
                                                   Pageable pageable) {

        try {
            Long cidParse = 0L;
            try {
                cidParse = Long.parseLong(cid);
            } catch (NumberFormatException ex) {
                cidParse = 0L;
            }
            return ResponseUtils.handlerSuccess(portalService.filterTenderNoticePortal(cidParse, uid, filter, letter, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/confirm-referral")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity confirmReferral(@RequestHeader(value = "cid", required = false) Long cid,
                                          @RequestHeader(value = "uid", required = false) String uid,
                                          @RequestParam(required = false) Boolean check,
                                          @RequestParam(required = false) String biddingCode,
                                          @RequestParam(required = false) String vendorCode
    ) {
        try {
            return ResponseUtils.handlerSuccess(portalService.checkUploadReferral(cid, uid, check, biddingCode, vendorCode));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping(value = "/document/{refType}/{refId}/exist")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity postCheckExist(@RequestHeader("cid") Long cid,
                                         @RequestHeader(name = "uid", required = false) String uid,
                                         @PathVariable("refType") String refType,
                                         @PathVariable("refId") String refId,
                                         @RequestParam(required = false) String createBy,
                                         @RequestBody DocumentCheckExistCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(portalService.checkExist(cid, uid, refType, refId, cmd, createBy));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/bidding-package/tracking/{code}")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity postTracking(@RequestHeader("cid") Long cid,
                                       @RequestHeader(required = false) String uid,
                                       @PathVariable("code") String code,
                                       @RequestParam(required = false) String contentId) {
        try {
            String source = FromSourceEnum.PORTAL.getValue();
            return ResponseUtils.handlerSuccess(portalService.trackingViewIncrement(cid, uid, code, contentId, source));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/item-group")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity filterItemGroup(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @RequestParam(required = false) String search,
                                          @RequestParam(required = false) Integer status,
                                          Pageable pageable
    ) {
        try {

            return ResponseUtils.handlerSuccess(callMdService.filterItemGroup(cid, uid, search, status, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/business-sector")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity filterBusinessSector(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @RequestParam(required = false) String query,
                                               @RequestParam(required = false) Integer status,
                                               Pageable pageable
    ) {
        try {

            return ResponseUtils.handlerSuccess(callMdService.filterBusinessSector(cid, uid, query, status, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
