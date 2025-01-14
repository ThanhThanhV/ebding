package com.xdp.api;

import com.xdp.command.QuotationSearchDto;
import com.xdp.dto.QuotationDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.QuotationService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/quotation")
public class QuotationApi {

    private final QuotationService quotationService;

    @GetMapping("/item/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity itemFilter(@RequestHeader("cid") Long companyId,
                                     @RequestHeader("uid") String userId,
                                     @RequestBody QuotationSearchDto payload,
                                     Pageable pageable) {
        return ResponseUtils.handlerSuccess(quotationService.itemFilter(companyId, userId, payload,
                pageable));
    }

    @GetMapping("")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestParam("vendorCode") String vendorCode,
                                 @RequestParam("query") String query,
                                 @RequestParam("state") List<String> state,
                                 Pageable pageable) {
        return ResponseUtils.handlerSuccess(quotationService.filter(companyId, userId, query, state, vendorCode, pageable));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                  @PathVariable("id") Long quotationId) {
        return ResponseUtils.handlerSuccess(quotationService.findOne(companyId, userId, quotationId));
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity update(
            @RequestBody QuotationDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId,
            @PathVariable("id") Long quotationId) {

        return ResponseUtils.handlerSuccess(quotationService.update(companyId, userId, quotationId, payload));
    }

    @PostMapping()
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestBody QuotationDto createCommand) {
        try {
            return ResponseUtils.handlerSuccess(quotationService.create(companyId, userId, createCommand));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PostMapping("/change-state-active/{id}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity changeStateActive(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                            @PathVariable("id") Long quotationId) {
        try {
            quotationService.syncActive(companyId, userId, quotationId);
            return ResponseUtils.handlerSuccess();
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PostMapping("/change-state-inactive/{id}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity changeStateInactive(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                              @PathVariable("id") Long quotationId) {
        try {
            quotationService.syncInactive(companyId, userId, quotationId);
            return ResponseUtils.handlerSuccess();
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PostMapping("/change-state-cancel/{id}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity changeStateCancel(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                            @PathVariable("id") Long quotationId) {
        try {
            quotationService.syncCancel(companyId, userId, quotationId);
            return ResponseUtils.handlerSuccess();
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }
}
