package com.xdp.api;

import com.xdp.dto.VendorPrequalificationFormDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingPackageService;
import com.xdp.service.ItemCatalogV2Service;
import com.xdp.service.QuotationService;
import com.xdp.service.VendorPrequalificationFormService;
import com.xdp.service.VspPartService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/public")
public class PublicPortalApi {
    private final BiddingPackageService biddingPackageService;
    private final VspPartService vspPartService;
    private final VendorPrequalificationFormService service;
    private final QuotationService quotationService;
    private final ItemCatalogV2Service itemCatalogV2;

    @GetMapping("/bidding-package/{code}/interested-by-vendor/{vendorCode}")
    @ActionMapping(action = {EBidPermission.PUBLIC})
    public ResponseEntity filterInterestedBiddingPackage(@RequestHeader("cid") Long companyId,
                                                         @RequestHeader("uid") String userId,
                                                         @PathVariable("code") String biddingPackageCode,
                                                         @RequestParam(required = false) String email,
                                                         @PathVariable String vendorCode) {
        return ResponseUtils.handlerSuccess(biddingPackageService.filterInterestedBiddingPackage(companyId, biddingPackageCode, vendorCode, email));
    }

    @GetMapping("/vendor-selection-plan/bidding/{id}/part-items")
    @ActionMapping(action = {EBidPermission.PUBLIC})
    public ResponseEntity getItemsByBiddingCode(@RequestHeader("cid") Long companyId,
                                                @RequestHeader("uid") String actorId,
                                                @PathVariable String id,
                                                @RequestParam() String vendorId,
                                                @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                @RequestParam(required = false) String type,
                                                @RequestParam(required = false) List<String> partCodes) {
        return ResponseUtils.handlerSuccess(vspPartService.filterItemsByBiddingCode(companyId, actorId, id, vendorId, reOffer, type, partCodes));
    }

    /**
     * Danh mục hàng hoá MD mới (/v2/item) của công ty bên mua, cho cổng nhà cung cấp chọn khi chào hàng.
     * Trả [{id, code, name, unit}] — id lưu vào quotation_item.item_id. Public như danh mục cũ
     * ebidding-md-v2/public/item mà portal dùng trước đây.
     */
    @GetMapping("/quotation/item-catalog")
    @ActionMapping(action = {EBidPermission.PUBLIC})
    public ResponseEntity quotationItemCatalog(@RequestHeader("cid") Long companyId,
                                               @RequestHeader(value = "uid", required = false, defaultValue = "system") String userId) {
        try {
            return ResponseUtils.handlerSuccess(quotationService.itemCatalog(companyId, userId));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    /**
     * Danh mục hàng hoá MD mới (/v2/item) của công ty {@code cid}, cho cổng nhà cung cấp (hồ sơ sơ tuyển NCC — lưu theo
     * đúng cid, khác chào hàng lưu theo công ty nguồn). Trả [{id, code, name, unit}]; thay ebidding-md-v2/public/item/all.
     */
    @GetMapping("/item-catalog")
    @ActionMapping(action = {EBidPermission.PUBLIC})
    public ResponseEntity itemCatalog(@RequestHeader("cid") Long companyId) {
        try {
            return ResponseUtils.handlerSuccess(itemCatalogV2.simpleList(companyId));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PostMapping("/vendor-prequalification-form")
    @ActionMapping(action = {EBidPermission.PUBLIC})
    public ResponseEntity create(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestBody VendorPrequalificationFormDto createCommand) {
        try {
            return ResponseUtils.handlerSuccess(service.create(companyId, userId, createCommand));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }



}
