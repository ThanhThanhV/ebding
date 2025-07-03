package com.xdp.api;

import com.xdp.command.*;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.NegotiationContractReportService;
import com.xdp.service.NegotiationLetterService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/negotiation-report")
public class NegotiationContractReportApi {
    private final NegotiationContractReportService negotiationContractReportService;
    private final NegotiationLetterService negotiationLetterService;

    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestParam(required = false) String letter,
                                 @RequestParam(required = false) String biddingPackageCode,
                                 @RequestParam(required = false) List<String> state,
                                 @RequestParam(required = false) List<String> vendorSelectionMethod,
                                 @RequestParam(required = false) List<String> vendorSelectionType,
                                 @RequestParam(required = false) String type,
                                 @RequestParam(required = false) String biddingPackageType,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(negotiationContractReportService.filter(
                    companyId, userId, letter, biddingPackageCode, state, vendorSelectionMethod, vendorSelectionType,
                    type,biddingPackageType, pageable));

        } catch (ParseException parseException) {
            return ResponseUtils.handlerException(parseException);
        }
    }
//
//    @PostMapping
//    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
//    public ResponseEntity create(@RequestHeader("cid") Long companyId,
//                                 @RequestHeader("uid") String userId,
//                                 @RequestBody @Valid NegoCreateUpdateCommand command) {
//        try {
//            return ResponseUtils.handlerSuccess(negotiationContractReportService.createNego(companyId, userId, command));
//        } catch (Exception ex) {
//            return ResponseUtils.handlerException(ex);
//        }
//    }


//    //cập nhật 1 phần
//    @PutMapping("/part/{id}")
//    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
//    public ResponseEntity updatePart(@RequestHeader("cid") Long companyId,
//                                     @RequestHeader("uid") String userId,
//                                     @PathVariable Long id,
//                                     @RequestBody @Valid NegoUpdateCommand command) {
//        try {
//            return ResponseUtils.handlerSuccess(negotiationContractReportService.updateNegoPart(companyId, userId, id, command));
//        } catch (Exception ex) {
//            return ResponseUtils.handlerException(ex);
//        }
//    }

    @PutMapping("/all-part/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateAllPart(@RequestHeader("cid") Long companyId,
                                        @RequestHeader("uid") String userId,
                                        @PathVariable Long id,
                                        @RequestBody @Valid List<NegoUpdateCommand> command) {
        try {
            return ResponseUtils.handlerSuccess(negotiationContractReportService.updateAllPart(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }


    @PostMapping("/create/report")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createNegoReport(@RequestHeader("cid") Long companyId,
                                           @RequestHeader("uid") String userId,
                                           @RequestParam(required = false, defaultValue = "0") String reOffer,
                                           @RequestBody @Valid NegoReportCreateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(negotiationContractReportService.createNegoReport(companyId, userId, command, reOffer));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/report-detail/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity negoDetailReport(@RequestHeader("cid") Long companyId,
                                           @RequestHeader("uid") String userId,
                                           @PathVariable("id") Long id) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.findOneNegoReport(companyId, userId, id));
    }

    @GetMapping("/report-items-detail/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity negoDetailReport(@RequestHeader("cid") Long companyId,
                                           @RequestHeader("uid") String userId,
                                           @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.getItemsDetail(companyId, userId, biddingCode));
    }


    @PutMapping("/report/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateNegoReportPart(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String userId,
                                               @PathVariable Long id,
                                               @RequestBody @Valid NegoReportDetailFormUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(negotiationContractReportService.updateNegoReportPart(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    //cập nhật cả biên bản
    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable Long id,
                                 @RequestBody @Valid NegoCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(negotiationContractReportService.updateNego(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") Long id) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.findOneNego(companyId, userId, id));
    }


    //    @GetMapping("/report/{biddingCode}")
//    public ResponseEntity detailReport(@RequestHeader("cid") Long companyId,
//                                 @RequestHeader("uid") String userId,
//                                 @PathVariable("biddingCode") String biddingCode) {
//        return ResponseUtils.handlerSuccess(negotiationContractReportService.getDetailOneNego(companyId, userId, biddingCode));
//    }
    @GetMapping("/report/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity detailReport(@RequestHeader("cid") Long companyId,
                                       @RequestHeader("uid") String userId,
                                       @RequestParam String vendorCode,
                                       @RequestParam(required = false) String reportId,
                                       @RequestParam(required = false, defaultValue = "0") String reOffer,
                                       @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.getNewestNegoDate(companyId, userId, biddingCode, vendorCode, reportId, reOffer));
    }

    @PostMapping("/change-state/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity test(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String userId,
                               @RequestParam() String state,
                               @PathVariable("id") Long id) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.changeState(companyId, userId, id, state));
    }

    @PostMapping("/confirm/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity confirmNegotiation(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String userId,
                               @PathVariable("id") Long id) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.confirm(companyId, userId, id));
    }

    @GetMapping("/check-part/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity checkPart(@RequestHeader("cid") Long companyId,
                                    @RequestHeader("uid") String userId,
                                    @RequestParam(required = false, defaultValue = "0") String reOffer,
                                    @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.checkPartPending(companyId, userId, biddingCode, reOffer));
    }

    @GetMapping("/part/vendor/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getListVendor(@RequestHeader("cid") Long companyId,
                                        @RequestHeader("uid") String userId,
                                        @RequestParam(required = false, defaultValue = "0") String reOffer,
                                        @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.getListVendor(companyId, userId, biddingCode, reOffer));
    }

    @GetMapping("/success/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getListVendorSuccessInPart(@RequestHeader("cid") Long companyId,
                                                     @RequestHeader("uid") String userId,
                                                     @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                     @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.getListVendorSuccessInPartV2(companyId, userId, biddingCode, reOffer));
    }

    //    api lay thong tin nha thau va hang hoa dich vu theo nha thau de tao phe duyet ket qua lua ch  on nha thau
//    version 1
    @Deprecated
    @GetMapping("/bidding-package/{biddingCode}/apply-document-appraisal-report")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getListVendorPass(@RequestHeader("cid") Long companyId,
                                            @RequestHeader("uid") String userId,
                                            @RequestParam(required = false, defaultValue = "0") String reOffer,
                                            @PathVariable("biddingCode") String biddingCode,
                                            @RequestParam(required = false) List<String> type) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.getListVendorByFirstBiddingType(companyId, userId, biddingCode, reOffer, type));
    }

    //    api lay thong tin nha thau va hang hoa dich vu theo nha thau de tao phe duyet ket qua lua chon nha thau
//    version 2
    @GetMapping("/bidding-package/{biddingCode}/document-appraisal-report/vendor-info")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getListVendorV2(@RequestHeader("cid") Long companyId,
                                          @RequestHeader("uid") String userId,
                                          @RequestParam(required = false, defaultValue = "0") String reOffer,
                                          @PathVariable("biddingCode") String biddingCode,
                                          @RequestParam(required = false) String biddingType,
                                          @RequestParam(required = false) List<String> type) {
        try {
            return ResponseUtils.handlerSuccess(negotiationContractReportService.findVendorsForDocumentAppraisalReport
                    (companyId, userId, biddingCode, reOffer, biddingType, type));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/bidding-package/{biddingCode}/document-appraisal-report")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findListVendorByPart(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String userId,
                                               @RequestParam(required = false, defaultValue = "0") String reOffer,
                                               @PathVariable("biddingCode") String biddingCode,
                                               @RequestParam String partCode,
                                               @RequestParam(required = false) List<String> type) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.findListVendorPassByPart
                (companyId, userId, biddingCode, reOffer, partCode, type));
    }

//    @DeleteMapping("/{id}")
//    public ResponseEntity delete(@RequestHeader("cid") Long companyId,
//                                 @RequestHeader("uid") String userId,
//                                 @PathVariable("id") Long id) throws Exception {
//        return ResponseUtils.handlerSuccess(negotiationContractReportService.delete(id, userId, companyId));
//    }

    //    api lay dan sach nha thau, thong tin hang hoa dich vu theo nha thau de tao bao cao ket qua dam phan
    @GetMapping("/bidding-package/{biddingPackageCode}/vendor-info")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findVendorInfo(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String userId,
                                         @RequestParam(required = false, defaultValue = "0") String reOffer,
                                         @PathVariable("biddingPackageCode") String biddingPackageCode) {
        try {
            return ResponseUtils.handlerSuccess(negotiationContractReportService.findVendorInfos(companyId, userId, biddingPackageCode, reOffer));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/list-bidding")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity canCreateBCKQDP(@RequestHeader("cid") Long companyId,
                                          @RequestHeader("uid") String userId,
                                          @RequestParam(required = false) List<String > code,
                                          @RequestParam(required = false) String query,
                                          Pageable pageable) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.canCreateBCKQDP(companyId, userId,code,query, pageable));
    }

    @GetMapping("/letter/list-bidding")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity canCreateCVDP(@RequestHeader("cid") Long companyId,
                                        @RequestHeader("uid") String userId,
                                        @RequestParam(required = false) String query,
                                        Pageable pageable) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.canCreateCVDP(companyId, userId,query, pageable));
    }

    @GetMapping("/report/list-part/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAllPartForBCKQDP(@RequestHeader("cid") Long companyId,
                                              @RequestHeader("uid") String userId,
                                              @PathVariable("biddingCode") String biddingCode) {
        return ResponseUtils.handlerSuccess(negotiationContractReportService.getAllPartForBCKQDP(companyId, userId, biddingCode));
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
            negotiationContractReportService.syncApprove(cid, uid, request);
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
            negotiationContractReportService.syncReject(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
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
            negotiationContractReportService.syncWaiting(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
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
            negotiationContractReportService.syncCancel(cid, uid, request);
            negotiationContractReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            negotiationContractReportService.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-awaiting-contract-signature")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncAwaitingContractirSignature(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            negotiationContractReportService.syncAwaitingContractSignature(cid, uid, request);
            negotiationContractReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            negotiationContractReportService.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-contractor-return")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncContractorReturn(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            negotiationContractReportService.syncContractorReturn(cid, uid, request);
            negotiationContractReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            negotiationContractReportService.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-contractor-sign")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncContractorSign(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            negotiationContractReportService.syncContractorSign(cid, uid, request);
            negotiationContractReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            negotiationContractReportService.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }


    @PostMapping("/letter/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createNegotiationLetter(@RequestHeader("cid") Long companyId,
                                                  @RequestHeader("uid") String userId,
                                                  @RequestBody @Valid NegotiationLetterCommand command) {
        try {
            return ResponseUtils.handlerSuccess(
                    negotiationLetterService.createNegotiationLetter(companyId, userId, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/letter/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateNegotiationLetter(@RequestHeader("cid") Long companyId,
                                                  @RequestHeader("uid") String userId,
                                                  @PathVariable Long id,
                                                  @RequestBody @Valid NegotiationLetterCommand command) {
        try {
            return ResponseUtils.handlerSuccess(
                    negotiationLetterService.updateNegotiationLetter(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/letter/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getNegotiationLetter(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String userId,
                                               @PathVariable Long id) {
        return ResponseUtils.handlerSuccess(
                negotiationLetterService.getNegotiationLetter(companyId, id));
    }

}
