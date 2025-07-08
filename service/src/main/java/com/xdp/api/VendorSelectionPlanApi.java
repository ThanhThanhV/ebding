package com.xdp.api;

import com.xdp.command.*;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.VendorSelectionPlanService;
import com.xdp.service.VspPartService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/vendor-selection-plan")
public class VendorSelectionPlanApi {
    private final VendorSelectionPlanService vendorSelectionPlanService;
    private final VspPartService vspPartService;

    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestParam(required = false) String query,
                                 @RequestParam(required = false) List<String> state,
                                 @RequestParam(required = false) List<String> biddingType,
                                 @RequestParam(required = false) List<String> vendorSelectionMethod,
                                 @RequestParam(required = false) List<String> contractType,
                                 @RequestParam(required = false) String from, @RequestParam(required = false) String to,
                                 Pageable pageable) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.filter
                (companyId, userId, query, state, biddingType, vendorSelectionMethod, contractType, from, to, pageable));
    }

    @PostMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity search(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody(required = false) Map<String,Object> req,
                                 Pageable pageable) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.search
                (companyId, userId,req, pageable));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDetail(@RequestHeader("cid") Long cid,
                                    @RequestHeader("uid") String uid,
                                    @PathVariable Long id) {
        try {
            return ResponseUtils.handlerSuccess(vendorSelectionPlanService.detail(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/get-by-bidding/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDetailFromBidding(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable(value = "biddingCode") String biddingCode,
                                               @RequestParam(required = false) String level) {
        try {
            return ResponseUtils.handlerSuccess(vendorSelectionPlanService.getDetailFromBidding(cid, biddingCode, level));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity createOrUpdate(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @RequestBody @Valid VspCreateUpdateCommand command) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.createOrUpdate(companyId, actorId, command));
    }

    @GetMapping("/{id}/part-items")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getItemsByParts(@RequestHeader("cid") Long companyId,
                                          @RequestHeader("uid") String actorId,
                                          @PathVariable Long id, @RequestParam(required = false) String query,
                                          @RequestParam(required = false) String level) {
        return ResponseUtils.handlerSuccess(vspPartService.filterItemsByParts(companyId, id, query, level));
    }


    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity delete(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable Long id) {
        vendorSelectionPlanService.delete(companyId, actorId, id);
        return ResponseUtils.handlerSuccess();
    }

    @PutMapping("/{id}/change-state")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.SWITCH_PLAN, EBidPermission.ADMIN})
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId,
                                      @RequestHeader("uid") String actorId,
                                      @PathVariable Long id, @RequestBody VspStateCommand command) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.changeState(companyId, actorId, id,
                command.getNextState(), command.getReason(), null));
    }

    @GetMapping("/{id}/items")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getItemsByPartsV2(@RequestHeader("cid") Long companyId,
                                            @RequestHeader("uid") String actorId,
                                            @PathVariable Long id, @RequestParam(required = false) String query,
                                            @RequestParam(required = false) String part, Pageable pageable) {
        return ResponseUtils.handlerSuccess(vspPartService.filterItemsByPartsV2(companyId, id, query, part, pageable));
    }

    @GetMapping("/items/bidding-package/{biddingPackageCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterItemsByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                      @RequestHeader("uid") String actorId,
                                                      @PathVariable String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.filterPartItemsByBiddingPackage(companyId, biddingPackageCode));
    }

    //check if vsp has any approved vsp state and approved avsp state
    @GetMapping("/check-approve-state/{biddingPackageCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity checkApprovedStateByBpCode(@RequestHeader("cid") Long companyId,
                                                      @RequestHeader("uid") String actorId,
                                                      @PathVariable String biddingPackageCode) {
        try {
            return ResponseUtils.handlerSuccess(vendorSelectionPlanService.checkApprovedStateByBpCode(companyId, biddingPackageCode));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }


    //    api lay danh sach hang hoa, dich vụ duoc bao gia theo nha thau de lam bien ban dam phan hop dong
    //    KHONG SU DUNG
    @Deprecated
    @GetMapping("/{biddingPackageCode}/part/items")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getItemsByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                   @RequestHeader("uid") String actorId,
                                                   @RequestParam(required = false) String vendorCode,
                                                   @RequestParam(required = false) List<String> partCodes,
                                                   @RequestParam(required = false, defaultValue = "0") String partCode,
                                                   @PathVariable String biddingPackageCode,
                                                   @RequestParam(required = false) List<String> type) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.getItemsByBiddingPackage(companyId, biddingPackageCode,
                vendorCode, partCode, partCodes, type));
    }

    @GetMapping("/all-part/{biddingPackageCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAllPart(@RequestHeader("cid") Long companyId,
                                     @RequestHeader("uid") String actorId,
                                     @PathVariable String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.getAllPart(companyId, biddingPackageCode));
    }

    //    api lay thong tin bao gia dung chung cho cac man bao gia tren web portal, ho so nha thau, hieu chinh bao gia, bien ban dam phan
    @GetMapping("bidding/{id}/part-items")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getItemsByBiddingCode(@RequestHeader("cid") Long companyId,
                                                @RequestHeader("uid") String actorId,
                                                @PathVariable String id,
                                                @RequestParam() String vendorId,
                                                @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                @RequestParam(required = false) String type,
                                                @RequestParam(required = false) List<String> partCodes) {
        return ResponseUtils.handlerSuccess(vspPartService.filterItemsByBiddingCode(companyId, actorId, id, vendorId, reOffer, type, partCodes));
    }

    @PostMapping("/{biddingPackageCode}/items/update")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updatePart(@RequestHeader("cid") Long companyId,
                                     @RequestHeader("uid") String actorId,
                                     @PathVariable("biddingPackageCode") String biddingPackageCode,
                                     @RequestParam String vendorId,
                                     @RequestParam(required = false, defaultValue = "0") String reOffer,
                                     @RequestBody @Valid List<VspPartCreateCommand> command,
                                     @RequestParam(required = false, defaultValue = "PORTAL") String type) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.updatePart(companyId, actorId, command, biddingPackageCode, vendorId, reOffer, type));
    }

    @Deprecated
    @PostMapping("/{biddingCode}/items/new-price")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateNewPrice(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @PathVariable("biddingCode") String biddingCode,
                                         @RequestBody @Valid List<VspPartCreateCommand> command) {
        return ResponseUtils.handlerSuccess(vspPartService.updateNewPricePerUnit(companyId, actorId, biddingCode, command));
    }

    @PostMapping("/bidding-package/{biddingCode}/vendor/{vendorCode}/confirm-quotation")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updatePriceAfterNegotiate(@RequestHeader("cid") Long companyId,
                                                    @RequestHeader("uid") String actorId,
                                                    @PathVariable("biddingCode") String biddingCode,
                                                    @PathVariable("vendorCode") String vendorCode,
                                                    @RequestBody @Valid List<VspPartCreateCommand> command) {
        return ResponseUtils.handlerSuccess(vspPartService.updatePriceAfterNegotiate(companyId, actorId, biddingCode, vendorCode, command));
    }


    @GetMapping("bidding/{id}/calculate-price")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity calculatePrice(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @PathVariable String id,
                                         @RequestParam() String vendorId,
                                         @RequestParam(required = false, defaultValue = "0") String reOffer,
                                         @RequestParam(required = false, defaultValue = "PORTAL") String type) {
        return ResponseUtils.handlerSuccess(vspPartService.calculatePrice(companyId, actorId, id, vendorId, reOffer, type));
    }

    @GetMapping("/bidding-package/{code}/enquire-quotation-info")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity enquireQuotationInfo(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String actorId,
                                               @RequestParam(required = false, defaultValue = "0") String reOffer,
                                               @PathVariable("code") String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(vspPartService.findQuotationInfo(companyId, biddingPackageCode, reOffer));
    }

    //    api lấy thông tin báo giá của nhà thầu từ biên bản đàm phán để tạo báo cáo đàm phán => lấy từ hồ sơ nhà thầu hoặc hiệu chỉnh báo giá
//    type = VENDOR_DOC
    @GetMapping("/bidding-package/{code}/enquire-for-negotiation")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findQuotationItemsForNegotiateReport(@RequestHeader("cid") Long companyId,
                                                               @RequestHeader("uid") String actorId,
                                                               @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                               @PathVariable("code") String biddingPackageCode,
                                                               @RequestParam List<String> type) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.getQuotationItemsForNegotiation
                (companyId, biddingPackageCode, reOffer, type));
    }

    //    api chốt báo giá ở các màn hồ sơ nhà thầu, hiệu chỉnh báo giá, biên bản đàm phán, chào lại giá
    @PutMapping("/bidding-package/{code}/confirm-quotation")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity confirmQuotation(@RequestHeader("cid") Long companyId,
                                           @RequestHeader("uid") String actorId,
                                           @PathVariable("code") String biddingPackageCode,
                                           @RequestBody @Valid QuotationItemConfirmCommand command) {
        vspPartService.confirmQuotationOfItems(companyId, actorId, biddingPackageCode, command);
        return ResponseUtils.handlerSuccess();
    }

    @GetMapping("/bidding-package/{code}/contractor-selection-result")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findQuotationForContractorSelectionResult(@RequestHeader("cid") Long companyId,
                                                                    @RequestHeader("uid") String actorId,
                                                                    @PathVariable("code") String biddingPackageCode,
                                                                    @RequestParam(required = false, defaultValue = "0") String reOffer) {
        return ResponseUtils.handlerSuccess(vspPartService.findQuotationForContractorSelectionResult
                (companyId, actorId, biddingPackageCode, reOffer));
    }

    @PostMapping("/create-from-package/{biddingPackageCode}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity createVirtualPlanDirectFromPackage(@RequestHeader("cid") Long companyId,
                                                             @RequestHeader("uid") String actorId,
                                                            @PathVariable("biddingPackageCode") String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.createVirtualPlanDirectFromPackage(
                companyId, actorId, biddingPackageCode));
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
            vendorSelectionPlanService.syncApprove(cid, uid, request);
            vendorSelectionPlanService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                vendorSelectionPlanService.checkLogError(request.toString() , ex.toString());
            } else {
                vendorSelectionPlanService.checkLogError("not data" , "not data");
            }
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
            vendorSelectionPlanService.syncReject(cid, uid, request);
            vendorSelectionPlanService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                vendorSelectionPlanService.checkLogError(request.toString() , ex.toString());
            } else {
                vendorSelectionPlanService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);

        }
    }

    @PostMapping("/sync-waiting")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncWaiting(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            vendorSelectionPlanService.syncWaiting(cid, uid, request);
            vendorSelectionPlanService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                vendorSelectionPlanService.checkLogError(request.toString() , ex.toString());
            } else {
                vendorSelectionPlanService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-cancel")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncCancel(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            vendorSelectionPlanService.syncCancel(cid, uid, request);
            vendorSelectionPlanService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            vendorSelectionPlanService.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }
}
