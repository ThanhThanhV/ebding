package com.xdp.api;

import com.xdp.command.*;
import com.xdp.command.filter.BiddingPackageEmployeeFilter;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.tenant.TenantNotFoundException;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.*;
import com.xdp.service.erp.BiddingPackagePoSourceService;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.EBidPermission;
import com.xdp.utils.enums.FromSourceEnum;
import com.xdp.utils.enums.ScheduleActionEnum;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-package")
public class BiddingPackageApi {
    private final BiddingPackageService biddingPackageService;
    private final BiddingPackageItemService biddingPackageItemService;
    private final BiddingPackagePoSourceService biddingPackagePoSourceService;
    private final BiddingPackageDocumentService biddingPackageDocumentService;
    private final VendorShortlistService vendorShortlistService;
    private final BpUnusualSituationService bpUnusualSituationService;
    private final BiddingPackageReportService biddingPackageReportService;
    private final TenantManager tm;
    private static final Logger LOGGER = LoggerFactory.getLogger(BiddingPackageService.class);

    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestParam(required = false) String query,
                                 @RequestParam(required = false) List<String> state,
                                 @RequestParam(required = false) List<String> partState,
                                 @RequestParam(required = false) List<String> code,
                                 @RequestParam(required = false) List<String> biddingType,
                                 @RequestParam(required = false) List<String> vendorSelectionMethod,
                                 @RequestParam(required = false) List<String> contractType,
                                 @RequestParam(required = false) List<String> biddingPackageType,
                                 @RequestParam(required = false) List<String> prNumbers,
                                 @RequestParam(required = false) List<String> buyerCodes,
                                 @RequestParam(required = false) List<String> createdByIds,
                                 @RequestParam(required = false) Instant toDueDate,
                                 @RequestParam(required = false) Instant fromDueDate,
                                 @RequestParam(required = false) Instant closeTimeStart,
                                 @RequestParam(required = false) Instant closeTimeEnd,
                                 @RequestParam(required = false, defaultValue = "1") Integer sortRecord,
                                 @RequestParam(required = false) Integer canceled,
                                 @RequestParam(required = false) Integer canCancel,
                                 @RequestParam(required = false) Boolean canCreateDocumentary,
                                 @RequestParam(required = false) Boolean hasPrOverPriceCeiling,
                                 @RequestParam(required = false) String taxNumber,
                                 @RequestParam(required = false) List<String> type,
                                 @RequestParam(required = false) Long amountFrom,
                                 @RequestParam(required = false) Long amountTo,
                                 @RequestParam(required = false, defaultValue = "false") Boolean includeDirectPurchasePlanning,
                                 // Loại trừ hình thức LCNT, vd KHLCNT: excludeBiddingType=DIRECT_PURCHASE
                                 @RequestParam(required = false) List<String> excludeBiddingType,
                                 // Lĩnh vực mua sắm: gói có ít nhất 1 dòng hàng thuộc lĩnh vực đã chọn
                                 @RequestParam(required = false) List<Long> shoppingSectorIds,

                                 Pageable pageable) throws TenantNotFoundException {
        tm.setCurrentTenant(String.valueOf(companyId));
        return ResponseUtils.handlerSuccess(biddingPackageService.newFilter(
                companyId,
                userId,
                query,
                state,
                createdByIds,
                partState,
                code,
                biddingType,
                vendorSelectionMethod,
                contractType,
                biddingPackageType,
                prNumbers,
                canceled,
                canCancel,
                canCreateDocumentary,
                hasPrOverPriceCeiling,
                closeTimeStart,
                closeTimeEnd,
                toDueDate,
                fromDueDate,
                sortRecord,
                buyerCodes,
                taxNumber,
                type,
                amountFrom,
                amountTo,
                includeDirectPurchasePlanning,
                excludeBiddingType,
                shoppingSectorIds,
                null,
                pageable));
    }

    // Báo cáo chi tiết gói mua sắm: gói (theo quyền như filter) + PR và tổng giá trị PR
    @GetMapping("/report")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity report(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestParam(required = false) String query,
                                 // Phòng ban: đơn vị yêu cầu (requestUnitId) của YCMS trong gói
                                 @RequestParam(required = false) List<String> departmentIds,
                                 // Lĩnh vực mua sắm: gói có ít nhất 1 dòng hàng thuộc lĩnh vực đã chọn
                                 @RequestParam(required = false) List<Long> shoppingSectorIds,
                                 // Từ ngày - đến ngày theo ngày tạo gói (tính trọn ngày, giờ Việt Nam)
                                 @RequestParam(required = false) Instant fromDate,
                                 @RequestParam(required = false) Instant toDate,
                                 Pageable pageable) throws TenantNotFoundException {
        tm.setCurrentTenant(String.valueOf(companyId));
        return ResponseUtils.handlerSuccess(biddingPackageReportService.report(companyId, userId, query,
                departmentIds, shoppingSectorIds, fromDate, toDate, pageable));
    }

    @GetMapping("/{code}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                  @PathVariable("code") String code,
                                  @RequestParam(required = false) String props) {
        return ResponseUtils.handlerSuccess(biddingPackageService.findOneDetail(companyId, code, props));
    }
    @PostMapping("/employee")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findByEmployee(@RequestHeader("cid") Long companyId,
                                         @RequestParam(required = false) String type,
                                         @RequestParam (required = false) String entityType,
                                  @RequestBody BiddingPackageEmployeeFilter request) {
        return ResponseUtils.handlerSuccess(biddingPackageService.getEmployee(companyId, entityType, request, type));
    }

    @GetMapping(value = "/view/{code}")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity postView(@RequestHeader("cid") Long cid,
                                       @RequestHeader("uid") String uid,
                                       @PathVariable("code") String code,
                                       @RequestParam(required = false) String contentId) {
        try {
            String source = FromSourceEnum.ADMIN.getValue();
            return ResponseUtils.handlerSuccess(biddingPackageService.trackingView(cid, uid, code, contentId, source));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
    @GetMapping(value = "/viewCount/{code}")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity viewCount(@RequestHeader("cid") Long cid,
                                   @RequestHeader("uid") String uid,
                                   @PathVariable("code") String code) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageService.viewCount(cid, uid, code));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{code}/items")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterItemsByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                      @PathVariable("code") String code, Pageable pageable) {
        return ResponseUtils.handlerSuccess(biddingPackageItemService.findByBiddingPackage(companyId, code, pageable));
    }

    /**
     * Màn tạo PO (scm-po) chọn theo gói mua sắm: trả các PR kèm dòng thuộc gói, CÙNG cấu trúc với
     * scm-po {@code POST /pr-header/search-by} (body nhận cùng payload: purOrgId, purGroupId, remainingStock...).
     * Chỉ gói ở bước Đặt hàng mua sắm (PURCHASE_ORDER / PURCHASED).
     */
    @PostMapping("/{code}/po-source")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity poSource(@RequestHeader("cid") Long companyId,
                                   @RequestHeader("uid") String userId,
                                   @PathVariable("code") String code,
                                   @RequestBody(required = false) Map<String, Object> search,
                                   Pageable pageable) throws TenantNotFoundException {
        tm.setCurrentTenant(String.valueOf(companyId));
        int page = pageable.isPaged() ? pageable.getPageNumber() : 0;
        int size = pageable.isPaged() ? pageable.getPageSize() : 20;
        return ResponseUtils.handlerSuccess(
                biddingPackagePoSourceService.poSource(companyId, userId, code, search, page, size));
    }

    /**
     * Dòng của gói kèm id dòng PR scm-po (packageItemId, prCode, itemCode, scmPrLineId) — scm-po gọi nội bộ khi
     * lập PO theo hợp đồng eContract. Không kiểm trạng thái gói (scm-po kiểm hợp đồng đã duyệt).
     */
    @GetMapping("/{code}/scm-pr-lines")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity scmPrLines(@RequestHeader("cid") Long companyId,
                                     @PathVariable("code") String code) throws TenantNotFoundException {
        tm.setCurrentTenant(String.valueOf(companyId));
        return ResponseUtils.handlerSuccess(biddingPackagePoSourceService.scmPrLines(companyId, code));
    }

    @GetMapping("/{code}/test")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity test(@RequestHeader("cid") Long companyId,
                               @PathVariable("code") String code, Pageable pageable) {
        return ResponseUtils.handlerSuccess(biddingPackageItemService.test(code));
    }

    @GetMapping("/{code}/documents")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterDocumentsByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                          @PathVariable("code") String code, Pageable pageable) {
        return ResponseUtils.handlerSuccess(biddingPackageDocumentService.findByBiddingPackage(companyId, code, pageable));
    }

    @GetMapping("/{code}/vendor-shortlist")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterVendorShortlistByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                                @PathVariable("code") String code, Pageable pageable) {
        return ResponseUtils.handlerSuccess(vendorShortlistService.findByBiddingPackage(companyId, code, pageable));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity createOrUpdate(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                         @RequestBody BiddingPackageCreateUpdateCommand command) {
        try {
            LOGGER.info("Create or update bidding package in company '{}'", companyId);
            return ResponseUtils.handlerSuccess(biddingPackageService.createOrUpdate(companyId, userId, command));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PutMapping("/extend/{code}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity renewBiddingPackage(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                              @PathVariable("code") String code,
                                              @RequestBody @Valid BiddingPackageExtendCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageService.extendBiddingPackage(companyId, userId, code, command));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PutMapping("/update/bidding-type-and-method/{code}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateBiddingTypeAndMethod(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                                     @PathVariable("code") String code,
                                                     @RequestBody() BiddingTypeAndMethodUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageService.updateBiddingTypeAndMethod(companyId, userId, code, command));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PutMapping("/{code}/change-state")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                      @PathVariable("code") String code, @RequestBody BiddingPackageStateCommand command) {
        return ResponseUtils.handlerSuccess(biddingPackageService.changeState(companyId, userId, code, command.getNextState(), command.getReason()));
    }

    @DeleteMapping("/{code}")
    public ResponseEntity delete(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @PathVariable("code") String code) {
        biddingPackageService.delete(companyId, userId, code);
        return ResponseUtils.handlerSuccess();
    }

    @GetMapping("/available")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterAvailableBiddingPackage(@RequestHeader("cid") Long companyId,
                                                        @RequestHeader("uid") String userId,
                                                        @RequestParam(required = false) String query,
                                                        Pageable pageable) {
        return ResponseUtils.handlerSuccess(biddingPackageService.filterAvailableBiddingPackages(companyId, userId, query, pageable));
    }

    @PutMapping("/{code}/confirm-items")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity confirmItems(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                       @PathVariable("code") String code) {
        return ResponseUtils.handlerSuccess(biddingPackageService.confirmItems(companyId, userId, code));
    }

    @Deprecated
    @GetMapping("/tender-invitation-letter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterBpForLetter(@RequestHeader("cid") Long companyId,
                                            @RequestHeader("uid") String userId,
                                            @RequestParam(required = false) String query) {
        return ResponseUtils.handlerSuccess(biddingPackageService.filterBpForLetter(companyId, userId, query));
    }


    @GetMapping("/filter-general")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterGeneralBiddingPackage(@RequestHeader("cid") Long companyId,
                                                      BpGeneralCriteria criteria,
                                                      @RequestHeader("uid") String userId,
                                                      Pageable pageable) {
        return ResponseUtils.handlerSuccess(biddingPackageService.filterGeneralBiddingPackage(companyId, userId, criteria, pageable));
    }

    @GetMapping("/apply-letter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterBpApplyForLetters(@RequestHeader("cid") Long companyId,
                                                  @RequestHeader("uid") String userId,
                                                  @RequestParam() String typeLetter,
                                                  @RequestParam(value = "type", required = false) String type,
                                                  BpForLetterCriteria criteria,
                                                  Pageable pageable) {
        criteria.setTypeLetter(typeLetter);
        criteria.setType(type);
        return ResponseUtils.handlerSuccess(biddingPackageService.filterBPApplyForLetters(companyId, criteria, pageable));
    }

    @GetMapping("/{code}/interested-by-vendor/{vendorCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity filterInterestedBiddingPackage(@RequestHeader("cid") Long companyId,
                                                         @RequestHeader("uid") String userId,
                                                         @PathVariable("code") String biddingPackageCode,
                                                         @RequestParam(required = false) String email,
                                                         @PathVariable String vendorCode) {
        return ResponseUtils.handlerSuccess(biddingPackageService.filterInterestedBiddingPackage(companyId, biddingPackageCode, vendorCode, email));
    }

    @GetMapping("/{code}/unusual-situation-docs")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterUnusualSituationDocs(@RequestHeader("cid") Long companyId,
                                                     @RequestHeader("uid") String userId,
                                                     @PathVariable("code") String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(bpUnusualSituationService.filterByBiddingPackage(companyId, biddingPackageCode));
    }

    @PostMapping("/schedule/config/{code}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity setScheduleManual(@RequestHeader("cid") Long companyId,
                                            @RequestHeader("uid") String userId,
                                            @PathVariable("code") String biddingPackageCode,
                                            @RequestBody HashMap<String, Object> payloads) throws ParseException {
        Instant closeTime = LocalDateTime
                .parse(
                        payloads.get("closeTime").toString(),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
                )
                .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
                .toInstant();
        String cmd = payloads.get("action").toString(); // Constants.CMD_CREATE

        biddingPackageService.reminderPackageExpired(companyId, biddingPackageCode, closeTime, cmd, ScheduleActionEnum.CLOSE_PACKAGE.getValue());

        return ResponseUtils.handlerSuccess();
    }

    @PostMapping("/schedule/reset")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity resetScheduleClosePackage(@RequestHeader("cid") Long companyId,
                                                    @RequestHeader("uid") String userId) throws ParseException {
        return ResponseUtils.handlerSuccess(biddingPackageService.resetScheduleClosePackage(companyId));
    }

    @GetMapping("/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterByCodes(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                        @RequestParam(required = false) List<String> codes,
                                        @RequestParam(required = false) List<String> state,
                                        @RequestParam(required = false) List<String> biddingType,
                                        @RequestParam(required = false) List<String> vendorSelectionMethod,
                                        @RequestParam(required = false) List<String> contractType,
                                        @RequestParam(required = false) List<String> biddingPackageType,
                                        @RequestParam(required = false) String query,
                                        Pageable pageable) {
        return ResponseUtils.handlerSuccess(biddingPackageService.filterByCodes(companyId, userId, codes, state, biddingType,
                vendorSelectionMethod, contractType, biddingPackageType, query,
                pageable));
    }

    @GetMapping("/{code}/bidding-package-info")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findPRInfo(@RequestHeader("cid") Long companyId,
                                     @RequestHeader("uid") String userId,
                                     @PathVariable("code") String biddingPackageCode) {
        return ResponseUtils.handlerSuccess();
    }

    @PutMapping("/{code}/cancel-evaluation")
    @ActionMapping(action = {EBidPermission.CANCEL_EVALUATION, EBidPermission.ADMIN})
    public ResponseEntity cancelEvaluation(@RequestHeader("cid") Long companyId,
                                           @RequestHeader("uid") String userId,
                                           @PathVariable("code") String biddingPackageCode,
                                           @RequestBody BiddingPackageCancelCommand command) {
        try {
            biddingPackageService.cancelEvaluationInBiddingPackage(companyId, userId, biddingPackageCode, command, Constants.DIRECT_ACTION);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/move-and-grant-bids/{code}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity moveAndGrantBids(@RequestHeader("cid") Long companyId,
                                           @RequestHeader("uid") String userId,
                                           @PathVariable("code") String biddingPackageCode,
                                           @RequestBody MoveAndGrantBidsCommand cmd) {

        biddingPackageService.moveAndGrantBids(companyId, userId, biddingPackageCode, cmd);

        return ResponseUtils.handlerSuccess();
    }

//    @GetMapping("/test")
//    public ResponseEntity test(@RequestHeader("cid") Long companyId,
//                               @RequestHeader("uid") String userId,
//                               @RequestParam int[] aa,
//                               @RequestParam String[] input,
//                               @RequestParam int bb
//    ) {
//        return ResponseUtils.handlerSuccess(biddingPackageService.input(input));
//    }

    @PostMapping("/hard-cancel-part-of/{code}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity cancelPartOf(@RequestHeader("cid") Long companyId,
                                       @RequestHeader("uid") String userId,
                                       @PathVariable("code") String biddingPackageCode,
                                       @RequestBody HashMap<String, Object> cmd) {

        List<String> partCodes = (List<String>) cmd.get("partCodes");

        biddingPackageService.hardCancelPartOf(companyId, userId, biddingPackageCode, partCodes);

        return ResponseUtils.handlerSuccess();
    }

    @PostMapping("/move-and-grant/{code}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN, EBidPermission.SELF_CHECK})
    public ResponseEntity moveAndGrantBidsByPackage(@RequestHeader("cid") Long companyId,
                                                    @RequestHeader("uid") String userId,
                                                    @PathVariable("code") String biddingPackageCode) {

        try {
            return ResponseUtils.handlerSuccess(biddingPackageService.moveAndGrantBidsByPackage(companyId, userId, biddingPackageCode));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/grant-permission-member/{code}")
    @ActionMapping(action = {EBidPermission.GRANT, EBidPermission.ADMIN})
    public ResponseEntity grantPermissionForMember(@RequestHeader("cid") Long companyId,
                                                   @RequestHeader("uid") String userId,
                                                   @PathVariable("code") String biddingPackageCode) {

        try {
            return ResponseUtils.handlerSuccess(biddingPackageService.grantPermissionForMember(companyId, biddingPackageCode));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/migrate-grant-group")
    @ActionMapping(action = {EBidPermission.GRANT, EBidPermission.ADMIN})
    public ResponseEntity migrateGrantGroup(@RequestHeader("cid") Long companyId,
                                            @RequestHeader("uid") String userId,
                                            @RequestBody HashMap<String, Object> cmd) {

        try {
            return ResponseUtils.handlerSuccess(biddingPackageService.migrateGrantGroup(companyId, userId, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/grant/{code}")
    @ActionMapping(action = {EBidPermission.GRANT, EBidPermission.ADMIN})
    public ResponseEntity grantAll(@RequestHeader("cid") Long companyId,
                                   @RequestHeader("uid") String userId,
                                   @PathVariable("code") String biddingPackageCode) {

        try {
            return ResponseUtils.handlerSuccess(biddingPackageService.grantAll(companyId, biddingPackageCode));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/change-buyer/{code}")
    @ActionMapping(action = {EBidPermission.GRANT, EBidPermission.ADMIN})
    public ResponseEntity changeBuyer(@RequestHeader("cid") Long companyId,
                                      @RequestHeader("uid") String userId,
                                      @PathVariable("code") String biddingPackageCode,
                                      @RequestBody HashMap<String, Object> cmd) {

        try {
            String email = (String) cmd.get("email");
            return ResponseUtils.handlerSuccess(biddingPackageService.changeBuyer(companyId, biddingPackageCode, email));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/get-all")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAll(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid
    ) {
        return ResponseUtils.handlerSuccess(biddingPackageService.getAll(cid));
    }

    //api doi trang thai
    @PutMapping("/change-state/{code}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity changeStateBiddingPackage(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @PathVariable("code") String code,
            @RequestParam(required = true) Boolean bidOpenEvaluation
    ) {
        return ResponseUtils.handlerSuccess(biddingPackageService.changeStateNegotiateContractorSelection(cid, uid, code,bidOpenEvaluation));
    }
}
