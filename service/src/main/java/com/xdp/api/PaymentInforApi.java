package com.xdp.api;

import com.xdp.dto.PaymentInforDto;
import com.xdp.dto.PaymentInforSearchDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.PaymentInforService;
import com.xdp.utils.constant.EBidPermission;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payment-infor")
@Transactional
public class PaymentInforApi {

    private final PaymentInforService paymentInforService;

    @PostMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity create(
            @RequestBody PaymentInforDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) throws Exception {

        return ResponseUtils.handlerSuccess( paymentInforService.create(payload, userId, companyId));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDetail(@PathVariable("id") Long id,
                                    @RequestHeader("cid") Long companyId,
                                    @RequestHeader("uid") String uid
    ) {
        return ResponseUtils.handlerSuccess(paymentInforService.getDetail(id, companyId, uid));
    }

    @PostMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity search(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestBody PaymentInforSearchDto searchDto,
            Pageable pageable
    ) {
        return ResponseUtils.handlerSuccess(paymentInforService.search(searchDto, cid , uid, pageable));
    }

    @PutMapping("")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity update(
            @RequestBody PaymentInforDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess( paymentInforService.update(payload, userId, companyId));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity delete(
            @PathVariable Long id,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess( paymentInforService.delete(id));
    }

    @GetMapping("/get-all")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAll(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid
    ) {
        return ResponseUtils.handlerSuccess(paymentInforService.getAll(cid));
    }


}
