package com.xdp.api;

import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.ShoppingSectorBackfillService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/shopping-sector")
public class ShoppingSectorApi {

    private final ShoppingSectorBackfillService backfillService;

    /**
     * Bổ sung lĩnh vực mua sắm cho dòng hàng cũ đang trống (YCMS, đề nghị mua sắm, gói mua sắm, báo giá NCC,
     * báo giá chào hàng cạnh tranh, PO, giao nhận, hoá đơn) theo mã hàng trong danh mục MD.
     * Không ghi đè dòng đã có lĩnh vực. Mặc định dryRun = chỉ đếm.
     */
    @PostMapping("/backfill")
    @ActionMapping(action = { EBidPermission.ADMIN })
    public ResponseEntity backfill(@RequestHeader("cid") Long cid,
                                   @RequestParam(defaultValue = "true") boolean dryRun) {
        try {
            return ResponseUtils.handlerSuccess(backfillService.backfill(cid, dryRun));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
