package com.xdp.api;

import com.xdp.command.PoGrIntegrationConfigCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.PoGrIntegrationConfigService;
import com.xdp.utils.constant.EBidPermission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Cấu hình mô hình xử lý E-Bidding (tích hợp PO-GR ERP).
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/po-gr-integration-config")
public class PoGrIntegrationConfigApi {
    private final PoGrIntegrationConfigService poGrIntegrationConfigService;

    /** Cấu hình hiện tại của công ty. */
    @GetMapping("")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity get(@RequestHeader("cid") Long companyId) {
        return ResponseUtils.handlerSuccess(poGrIntegrationConfigService.getConfig(companyId));
    }

    /** Lưu cấu hình + ghi lịch sử thay đổi. */
    @PostMapping("")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity save(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String uid,
                               @RequestBody @Valid PoGrIntegrationConfigCommand command) {
        return ResponseUtils.handlerSuccess(poGrIntegrationConfigService.save(companyId, uid, command));
    }

    /** Lịch sử thay đổi cấu hình (Audit Log), mới nhất trước. */
    @GetMapping("/history")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity history(@RequestHeader("cid") Long companyId,
                                  Pageable pageable) {
        return ResponseUtils.handlerSuccess(poGrIntegrationConfigService.getHistory(companyId, pageable));
    }
}
