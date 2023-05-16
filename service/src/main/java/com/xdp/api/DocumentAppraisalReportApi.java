package com.xdp.api;

import com.xdp.command.DaReportCreateUpdateCommand;
import com.xdp.command.DaReportStateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.DocumentAppraisalReportService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.text.ParseException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/document-appraisal-report")
public class DocumentAppraisalReportApi {
    private final DocumentAppraisalReportService documentAppraisalReportService;

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody @Valid DaReportCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(documentAppraisalReportService.create(companyId, userId, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable String id,
                                 @RequestBody @Valid DaReportCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(documentAppraisalReportService.update(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(documentAppraisalReportService.findOne(companyId, userId, id));
    }

    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestParam(required = false) String query,
                                 @RequestParam(required = false) List<String> biddingPackageCode,
                                 @RequestParam(required = false) List<String> state,
                                 @RequestParam(required = false) List<String> biddingType,
                                 @RequestParam(required = false) List<String> vendorSelectionMethod,
                                 @RequestParam(required = false) List<String> contractType,
                                 @RequestParam(required = false) List<String> type,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(documentAppraisalReportService.filter
                    (companyId, userId, query, biddingPackageCode, state, biddingType, vendorSelectionMethod,
                            contractType, type, pageable));

        } catch (ParseException parseException) {
            return ResponseUtils.handlerException(parseException);
        }
    }

    @PutMapping("/{id}/change-state")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId,
                                      @RequestHeader("uid") String userId,
                                      @PathVariable("id") String id,
                                      @RequestBody DaReportStateCommand command) {
        return ResponseUtils.handlerSuccess(documentAppraisalReportService.changeState(companyId, userId, id, command));
    }
}
