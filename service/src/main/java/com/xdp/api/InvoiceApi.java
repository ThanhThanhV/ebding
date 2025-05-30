package com.xdp.api;

import com.xdp.dto.InvoiceDto;
import com.xdp.dto.InvoiceSearchDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.InvoiceService;
import com.xdp.utils.constant.EBidPermission;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/invoice")
@Transactional
public class InvoiceApi {
    private final InvoiceService invoiceService;

    @PostMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity create(
            @Valid @RequestBody InvoiceDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) throws Exception {

        return ResponseUtils.handlerSuccess( invoiceService.create(payload, userId, companyId));
    }

    @PostMapping("/check-integration")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity checkIntegration(
            @Valid @RequestBody InvoiceDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) throws Exception {

        return ResponseUtils.handlerSuccess( invoiceService.checkIntegration(companyId, userId, payload));
    }

    @PutMapping("/cancel-integration/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity cancelIntegration(
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId,
            @PathVariable("id") Long id
    ) throws Exception {

        return ResponseUtils.handlerSuccess( invoiceService.cancelIntegration(companyId, userId, id ));
    }



    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDetail(@PathVariable("id") Long id,
                                    @RequestHeader("cid") Long companyId
    ) {
        return ResponseUtils.handlerSuccess(invoiceService.getDetail(id, companyId));
    }

    @PostMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity search(
            @RequestHeader("cid") Long cid,
            @RequestBody InvoiceSearchDto searchDto,
            Pageable pageable
    ) throws ParseException {
        return ResponseUtils.handlerSuccess(invoiceService.search(searchDto, cid , pageable));
    }

    @PutMapping("")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity update(
            @RequestBody InvoiceDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess( invoiceService.update(payload, userId, companyId));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity delete(
            @PathVariable Long id,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess( invoiceService.delete(id));
    }

    @GetMapping("/get-all")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAll(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid
    ) {
        return ResponseUtils.handlerSuccess(invoiceService.getAll(cid));
    }

    @GetMapping("/vendor/{vendorId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAllByVendorId(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @PathVariable("vendorId") String vendorId
    ) {
        return ResponseUtils.handlerSuccess(invoiceService.findAllByVendorId(vendorId, cid));
    }

//    @GetMapping()
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity filter(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String uid,
//                                 @RequestParam(required = false) String query,
//                                 @RequestParam(required = false) List<String> contractId,
//                                 @RequestParam(required = false) List<String> purchaseRequisitionId,
//                                 @RequestParam(required = false) List<String> currencyCode,
//                                 @RequestParam(required = false) List<String> vendorId,
//                                 @RequestParam(required = false) String from,
//                                 @RequestParam(required = false) String to,
//                                 Pageable pageable) {
//        try {
//            return ResponseUtils.handlerSuccess(invoiceService.search(companyId, uid, query, contractId,
//                    purchaseRequisitionId, currencyCode, vendorId, from, to, pageable));
//        } catch (ParseException ex) {
//            return ResponseUtils.handlerException(ex);
//        }
//    }


}
