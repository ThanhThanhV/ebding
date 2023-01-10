package com.xdp.api;

import com.xdp.bsr.exception.BsrException;
import com.xdp.bsr.response.BsrResponse;
import com.xdp.command.BiddingDocumentCreateCommand;
import com.xdp.command.BiddingPackageCreateUpdateCommand;
import com.xdp.command.BiddingTypeAndMethodUpdateCommand;
import com.xdp.command.TemplateCreateCommand;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/bidding-document")
public class BiddingDocumentApi extends BaseApi<PolicyAndDeploy, String> {

    private final BiddingDocumentService biddingDocumentService;

    public BiddingDocumentApi(BiddingDocumentService service) {
        super(service);
        this.biddingDocumentService = service;
    }

    //API filter get list
    @PostMapping("/filter")
    public ResponseEntity filterBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                Pageable pageable) {

        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.filterBiddingDocument(cid, uid, pageable));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    //API create
    @PostMapping("/create")
    public ResponseEntity createBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @RequestBody BiddingDocumentCreateCommand command) {

        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.createBiddingDocument(cid, uid, command));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    //API update
    @PostMapping("/update")
    public ResponseEntity updateBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @RequestBody BiddingDocumentCreateCommand command) {

        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.createBiddingDocument(cid, uid, command));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }
    //API change state
}
