package com.xdp.api;

import com.xdp.command.PriceBankCreateCommand;
import com.xdp.command.PriceBankUpdateCommand;
import com.xdp.dto.CompareRequest;
import com.xdp.dto.CompareResponse;
import com.xdp.dto.PriceBankDto;
import com.xdp.dto.PriceBankFilterDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.import_excel.ImportExcelPriceBank;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.PriceBankService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/price-bank")
@Slf4j
public class PriceBankApi {

    private final PriceBankService priceBankService;
    private final com.xdp.service.PriceBankSyncService priceBankSyncService;

    /**
     * Tìm kiếm ngân hàng giá theo điều kiện
     */
    @PostMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterPriceBank(@RequestHeader("cid") Long cid,
                                          @RequestHeader(value = "uid", required = false) String uid,
                                          @RequestBody PriceBankFilterDto filter,
                                          Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(priceBankService.search(cid, filter, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /**
     * Xuất danh sách báo cáo ngân hàng giá theo các điều kiện
     */
    @PostMapping("/report")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity exportReportBySearch(@RequestHeader("cid") Long cid,
                                               @RequestHeader(value = "uid", required = false) String uid,
                                               @RequestBody PriceBankFilterDto filter,
                                               @RequestParam String type) {
        try {
            return priceBankService.exportReportBySearch(cid, filter, type);
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /**
     * Lấy thông tin chi tiết
     */
    /**
     * Chuyển item_id dữ liệu cũ (danh mục ebidding-md-v2) sang danh mục hàng MD mới theo mã hàng.
     * Chạy dryRun=true trước để xem số dòng chuyển được và danh sách không khớp; chạy lại nhiều lần an toàn.
     */
    /**
     * Kéo giá nhập kho (nguồn giá 5) từ phiếu nhập kho mua hàng đã duyệt bên kho (scm-inv) theo khoảng ngày chứng từ
     * (ISO-8601, bỏ trống = không giới hạn). Job tự chạy theo nspace.price-bank.* (yml); API này để kéo lại/kéo khoảng cũ.
     * Chạy lại an toàn: dòng phiếu đã kéo bị bỏ qua.
     */
    @PostMapping("/sync-inventory-receipts")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity syncInventoryReceipts(@RequestHeader("cid") Long cid,
                                                @RequestParam(required = false) java.time.Instant fromDate,
                                                @RequestParam(required = false) java.time.Instant toDate) {
        try {
            return ResponseUtils.handlerSuccess(priceBankSyncService.syncInventoryReceipts(cid, fromDate, toDate));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/migrate-item-ids")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity migrateItemIds(@RequestHeader("cid") Long cid,
                                         @RequestParam(defaultValue = "true") boolean dryRun) {
        try {
            return ResponseUtils.handlerSuccess(priceBankService.migrateItemIds(cid, dryRun));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getOnePriceBank(@RequestHeader("cid") Long cid,
                                          @RequestHeader(value = "uid", required = false) String uid,
                                          @PathVariable("id") Long id) {
        try {
            return ResponseUtils.handlerSuccess(priceBankService.getById(cid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /**
     * Tạo mới ngân hàng giá
     */
    @PostMapping("")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createPriceBank(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @RequestBody @Valid PriceBankCreateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(priceBankService.create(cid, uid, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /**
     * Cập nhật ngân hàng giá
     */
    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updatePriceBank(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @PathVariable("id") Long id,
                                          @RequestBody @Valid PriceBankUpdateCommand command) {
        try {
            if (!id.equals(command.getId())) {
                throw new IllegalArgumentException("ID trong path và body không khớp");
            }
            return ResponseUtils.handlerSuccess(priceBankService.update(cid, uid, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /**
     * Xóa ngân hàng giá
     */
    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity deletePriceBank(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @PathVariable("id") Long id) {
        try {
            priceBankService.delete(cid, id);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /**
     * Lấy lịch sử giá của một mặt hàng
     */
    @GetMapping("/history/item/{itemId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getPriceHistoryByItem(@RequestHeader("cid") Long cid,
                                                @RequestHeader(value = "uid", required = false) String uid,
                                                @PathVariable("itemId") Long itemId) {
        try {
            return ResponseUtils.handlerSuccess(priceBankService.getPriceHistoryByItem(cid, itemId));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /**
     * Lấy lịch sử giá của một mặt hàng từ một nhà cung cấp cụ thể
     */
    @GetMapping("/history/vendor/{vendorId}/item/{itemId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getPriceHistoryByVendorAndItem(@RequestHeader("cid") Long cid,
                                                         @RequestHeader(value = "uid", required = false) String uid,
                                                         @PathVariable("vendorId") String vendorId,
                                                         @PathVariable("itemId") Long itemId) {
        try {
            return ResponseUtils.handlerSuccess(priceBankService.getPriceHistoryByVendorAndItem(cid, vendorId, itemId));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/import/validate-data")
    public ResponseEntity<String> validate(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestBody List<ImportExcelPriceBank> request) {
        try {
            return ResponseUtils.handlerSuccess(priceBankService.validate(cid, uid, request));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/import/import-data")
    public ResponseEntity<String> importData(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestBody List<ImportExcelPriceBank> request) {
        try {
            return ResponseUtils.handlerSuccess(priceBankService.importData(cid, uid, request));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/get-all")
    public ResponseEntity getAll(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid) {
        try {
            return ResponseUtils.handlerSuccess(priceBankService.getAll(cid, uid));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/search-by-item-vendor")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getMapItemVendor(@RequestHeader("cid") Long cid,
                                          @RequestHeader(value = "uid", required = false) String uid,
                                          @RequestBody List<Long> itemIds) {
        try {
            return ResponseUtils.handlerSuccess(priceBankService.getMapItemVendor(cid, itemIds));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/build-map-item-vendor")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getMapItemVendor(@RequestHeader("cid") Long cid,
                                           @RequestHeader(value = "uid", required = false) String uid,
                                           @RequestBody CompareRequest request) {
        try {
            return ResponseUtils.handlerSuccess(priceBankService.buildCompareTableFull(request));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}