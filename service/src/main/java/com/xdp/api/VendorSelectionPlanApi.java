package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.VspCreateUpdateCommand;
import com.xdp.command.VspPartCreateCommand;
import com.xdp.command.VspStateCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.VendorSelectionPlanService;
import com.xdp.service.VspPartService;
import lombok.RequiredArgsConstructor;
import org.camunda.feel.syntaxtree.In;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/vendor-selection-plan")
public class VendorSelectionPlanApi {
    private final VendorSelectionPlanService vendorSelectionPlanService;
    private final VspPartService vspPartService;

    @GetMapping
    public ResponseEntity filter(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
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

    @GetMapping("/{id}")
    public ResponseEntity getDetail(@RequestHeader("cid") Long cid,
                                    @RequestHeader("uid") String uid,
                                    @PathVariable(value = "id") String id) {
        try {
            return ResponseUtils.handlerSuccess(vendorSelectionPlanService.detail(cid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/get-by-bidding/{biddingCode}")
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
    public ResponseEntity createOrUpdate(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                         @RequestBody @Valid VspCreateUpdateCommand command) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.createOrUpdate(companyId, actorId, command));
    }

    @GetMapping("/{id}/part-items")
    public ResponseEntity getItemsByParts(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                          @PathVariable String id, @RequestParam(required = false) String query,
                                          @RequestParam(required = false) String level) {
        return ResponseUtils.handlerSuccess(vspPartService.filterItemsByParts(companyId, id, query, level));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity delete(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                 @PathVariable String id) {
        vendorSelectionPlanService.delete(companyId, actorId, id);
        return ResponseUtils.handlerSuccess();
    }

    @PutMapping("/{id}/change-state")
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                      @PathVariable String id, @RequestBody VspStateCommand command) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.changeState(companyId, actorId, id,
                command.getNextState(), command.getReason()));
    }

    @GetMapping("/{id}/items")
    public ResponseEntity getItemsByPartsV2(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                            @PathVariable String id, @RequestParam(required = false) String query,
                                            @RequestParam(required = false) String part, Pageable pageable) {
        return ResponseUtils.handlerSuccess(vspPartService.filterItemsByPartsV2(companyId, id, query, part, pageable));
    }

    @GetMapping("/items/bidding-package/{biddingPackageCode}")
    public ResponseEntity filterItemsByBiddingPackage(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                                      @PathVariable String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.filterPartItemsByBiddingPackage(companyId, biddingPackageCode));
    }

    //    api lay danh sach hang hoa, dich vụ duoc bao gia theo nha thau de lam bien ban dam phan hop dong
    @GetMapping("/{biddingPackageCode}/part/items")
    public ResponseEntity getItemsByBiddingPackage(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                                   @RequestParam(required = false) String vendorCode,
                                                   @RequestParam(required = false, defaultValue = "0") String partCode,
                                                   @PathVariable String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.getItemsByBiddingPackage(companyId, biddingPackageCode, vendorCode, partCode));
    }

    @GetMapping("/all-part/{biddingPackageCode}")
    public ResponseEntity getAllPart(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                     @PathVariable String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.getAllPart(companyId, biddingPackageCode));
    }

    @GetMapping("bidding/{id}/part-items")
    public ResponseEntity getItemsByBiddingCode(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String actorId,
                                                @PathVariable String id, @RequestParam() String vendorId,
                                                @RequestParam(required = false, defaultValue = "0") String reOffer) {
        return ResponseUtils.handlerSuccess(vspPartService.filterItemsByBiddingCode(companyId, actorId, id, vendorId, reOffer));
    }

    @PostMapping("/{id}/items/update")
    public ResponseEntity updatePart(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                     @PathVariable String id,
                                     @RequestParam String vendorId,
                                     @RequestParam(required = false, defaultValue = "0") String reOffer,
                                     @RequestBody @Valid List<VspPartCreateCommand> command) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.updatePart(companyId, actorId, command, id, vendorId, reOffer));
    }

    @Deprecated
    @PostMapping("/{biddingCode}/items/new-price")
    public ResponseEntity updateNewPrice(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                         @PathVariable("biddingCode") String biddingCode,
                                         @RequestBody @Valid List<VspPartCreateCommand> command) {
        return ResponseUtils.handlerSuccess(vspPartService.updateNewPricePerUnit(companyId, actorId, biddingCode, command));
    }

    @PostMapping("/bidding-package/{biddingCode}/vendor/{vendorCode}/confirm-quotation")
    public ResponseEntity updatePriceAfterNegotiate(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                                    @PathVariable("biddingCode") String biddingCode,
                                                    @PathVariable("vendorCode") String vendorCode,
                                                    @RequestBody @Valid List<VspPartCreateCommand> command) {
        return ResponseUtils.handlerSuccess(vspPartService.updatePriceAfterNegotiate(companyId, actorId, biddingCode, vendorCode, command));
    }


    @GetMapping("bidding/{id}/calculate-price")
    public ResponseEntity calculatePrice(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                         @PathVariable String id,
                                         @RequestParam() String vendorId,
                                         @RequestParam(required = false, defaultValue = "0") String reOffer
    ) {
        return ResponseUtils.handlerSuccess(vspPartService.calculatePrice(companyId, actorId, id, vendorId, reOffer));
    }

    @GetMapping("/bidding-package/{code}/enquire-quotation-info")
    public ResponseEntity enquireQuotationInfo(@RequestHeader("cid") Long companyId, @RequestHeader("cid") String actorId,
                                               @RequestParam(required = false, defaultValue = "0") String reOffer,
                                               @PathVariable("code") String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(vspPartService.findQuotationInfo(companyId, biddingPackageCode, reOffer));
    }

    @GetMapping("/bidding-package/{code}/enquire-for-negotiation")
    public ResponseEntity findQuotationItemsForNegotiateReport(@RequestHeader("cid") Long companyId,
                                                               @RequestHeader("cid") String actorId,
                                                               @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                               @PathVariable("code") String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.getQuotationItemsForNegotiation
                (companyId, biddingPackageCode, reOffer));
    }
}
