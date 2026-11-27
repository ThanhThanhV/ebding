package com.xdp.api;

import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.ItemCatalogMigrationService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Chuyển dữ liệu ebidding sang danh mục hàng MD mới (/v2/item). */
@RestController
@RequiredArgsConstructor
@RequestMapping("/item-catalog")
public class ItemCatalogApi {

    private final ItemCatalogMigrationService migrationService;

    /**
     * Chuyển id hàng đã lưu (ngân hàng giá, KHMS, giá chuẩn) từ danh mục ebidding-md-v2 sang danh mục MD mới theo mã.
     * Chạy dryRun=true trước để xem số dòng chuyển được và danh sách không khớp; chạy lại nhiều lần an toàn.
     */
    @PostMapping("/migrate")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity migrate(@RequestHeader("cid") Long cid,
                                  @RequestParam(defaultValue = "true") boolean dryRun) {
        try {
            return ResponseUtils.handlerSuccess(migrationService.migrate(cid, dryRun));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
