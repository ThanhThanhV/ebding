package com.xdp.api;

import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.ContractPrefillService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/contract-prefill")
public class ContractPrefillApi {

    private final ContractPrefillService contractPrefillService;

    /**
     * Dữ liệu prefill màn tạo hợp đồng bên ui-econtract. KHÔNG tạo hợp đồng.
     *
     * @param source   quotation (mua sắm trực tiếp) | evaluation (chào giá cạnh tranh)
     * @param srcId    mã gói mua sắm (quotation) hoặc id đánh giá (evaluation)
     * @param vendorId NCC được chọn
     */
    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity prefill(@RequestHeader("cid") Long cid,
                                  @RequestHeader("uid") String uid,
                                  @RequestParam(defaultValue = ContractPrefillService.SOURCE_QUOTATION) String source,
                                  @RequestParam String srcId,
                                  @RequestParam(required = false) String vendorId) {
        try {
            return ResponseUtils.handlerSuccess(contractPrefillService.build(cid, source, srcId, vendorId));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
