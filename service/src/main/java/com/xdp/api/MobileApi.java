package com.xdp.api;

import com.xdp.command.RegistryBiddingPackageCommand;
import com.xdp.command.SingleContractFilterCommand;
import com.xdp.command.SubmitBiddingPackageDocumentCommand;
import com.xdp.dto.FilterTenderNoticeDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.MobileService;
import com.xdp.service.PortalService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mobile")
public class MobileApi {
    private final MobileService mobileService;



    @PostMapping("/single-contract/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterTenderNotice(@RequestHeader("uid") String uid,
                                             @RequestHeader("cid") Long cid,
                                             @RequestBody SingleContractFilterCommand command,
                                             Pageable pageable) {

        try {
            return ResponseUtils.handlerSuccess(mobileService.findAllSingleContract(cid, uid, command, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping(value = "/tender-notice/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody FilterTenderNoticeDto filter,
                                 @RequestParam(required = false) String letter,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(mobileService.filterTenderNotice(cid, uid, filter, letter, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    //API get one
    @GetMapping("/tender-notice/get-by-id/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getOneTenderNotice(@RequestHeader(value = "cid", required = false) Long cid,
                                             @RequestHeader(value = "uid", required = false) String uid,
                                             @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(mobileService.tenderNoticeGetById(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
