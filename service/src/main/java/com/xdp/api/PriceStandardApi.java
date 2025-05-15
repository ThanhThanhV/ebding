package com.xdp.api;

import com.xdp.dto.PriceStandardDetailRequestDto;
import com.xdp.dto.PriceStandardDto;
import com.xdp.dto.report_dto.contractor.VendorReportFilter;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.PriceStandardService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/price-standard")
@Slf4j
public class PriceStandardApi {

    private final PriceStandardService priceStandardService;

    @PostMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity search(@RequestHeader("cid") Long cid,
                                 @RequestHeader(value = "uid", required = false) String uid,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(priceStandardService.search(cid, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/get-all")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAll(@RequestHeader("cid") Long cid,
                                 @RequestHeader(value = "uid", required = false) String uid,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(priceStandardService.getAll(cid));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDetail(@RequestHeader("cid") Long cid,
                                    @RequestHeader(value = "uid", required = false) String uid,
                                    @PathVariable("id") Long id) {
        try {
            return ResponseUtils.handlerSuccess(priceStandardService.getDetail(cid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody PriceStandardDto request) {
        try {
            return ResponseUtils.handlerSuccess(priceStandardService.create(cid, uid, request));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @PathVariable("id") Long id,
                                 @RequestBody PriceStandardDto request) {
        try {
            if (!id.equals(request.getId())) {
                throw new IllegalArgumentException("ID trong path và body không khớp");
            }
            return ResponseUtils.handlerSuccess(priceStandardService.update(id, cid, uid, request));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity deletePriceBank(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @PathVariable("id") Long id) {
        try {
            priceStandardService.delete(cid, id);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }


    /**
     * Lấy danh sách chi tiết của bảng giá tiêu chuẩn
     */
    @GetMapping("/{priceStandardId}/details")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity priceStandardDetail(@RequestHeader("cid") Long cid,
                                              @RequestHeader(value = "uid", required = false) String uid,
                                              @PathVariable("priceStandardId") Long priceStandardId) {
        try {
            return ResponseUtils.handlerSuccess(priceStandardService.priceStandardDetail(cid, priceStandardId));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/details-by-item")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity priceStandardDetailByItems(@RequestHeader("cid") Long cid,
                                                     @RequestHeader(value = "uid", required = false) String uid,
                                                     @RequestBody PriceStandardDetailRequestDto request) {
        try {
            return ResponseUtils.handlerSuccess(priceStandardService.priceStandardDetailByItems(cid, request));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/export/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity<?> exportVendorReport(@Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid,
                                                @PathVariable Long id,
                                                @RequestBody Map<String, String> payload
    ) throws Exception {
        return priceStandardService.export(cid, id, payload);
    }

    @PostMapping("/sync-approve")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncApprove(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            priceStandardService.syncApprove(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-reject")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncReject(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            priceStandardService.syncReject(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);

        }
    }

    @PostMapping("/sync-awaiting")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncAwaiting(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            priceStandardService.syncWaiting(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-init")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncInit(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            priceStandardService.syncInit(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}