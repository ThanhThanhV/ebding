package com.xdp.api;

import com.xdp.command.SupplierSelectResultCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.SupplierSelectionResultService;
import com.xdp.utils.constant.EBidPermission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/supplier-selection-result")
public class SupplierSelectionResultApi {
    private final SupplierSelectionResultService supplierSelectionResultService;

    @PostMapping("search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity search(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody Map<String, Object> request,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(supplierSelectionResultService.search(
                    companyId, request, pageable));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody SupplierSelectResultCommand command) {
//        try {
            return ResponseUtils.handlerSuccess(supplierSelectionResultService.create(companyId, userId, command));
//        } catch (Exception ex) {
//            return ResponseUtils.handlerException(ex);
//        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable String id,
                                 @RequestBody @Valid SupplierSelectResultCommand command) {
        try {
            return ResponseUtils.handlerSuccess(supplierSelectionResultService.update(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/package-code/{packageCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("packageCode") String packageCode) {
        return ResponseUtils.handlerSuccess(supplierSelectionResultService.detail(companyId, userId, packageCode));
    }

    @GetMapping("/supplier/package-code/{packageCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getSuppliers(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("packageCode") String packageCode) {
        return ResponseUtils.handlerSuccess(supplierSelectionResultService.getSuppliers(companyId, userId, packageCode));
    }


    @GetMapping("/get-all")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAll(@RequestHeader("cid") Long companyId,
                                       @RequestHeader("uid") String userId) {
        return ResponseUtils.handlerSuccess(supplierSelectionResultService.getAll(companyId, userId));
    }
}
