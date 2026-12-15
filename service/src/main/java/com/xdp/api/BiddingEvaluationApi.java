package com.xdp.api;

import com.xdp.dto.BiddingEvaluationDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.BiddingEvaluationService;
import com.xdp.utils.constant.EBidPermission;
import com.xdp.utils.enums.EvaluationCriteriaType;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-evaluation")
public class BiddingEvaluationApi {
    private final BiddingEvaluationService biddingEvaluationService;

    //    api dùng cho nhà cung cấp đánh giá
    @GetMapping("/{id}/detail")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDetailByEvaluationType(@RequestHeader("cid") Long companyId,
                                                    @RequestHeader("uid") String actorId,
                                                    @RequestParam List<EvaluationCriteriaType> evaluationTypes,
                                                    @PathVariable Long id) {
        return ResponseUtils.handlerSuccess(biddingEvaluationService.getDetailByEvaluationType(companyId, actorId, id, evaluationTypes));
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable Long id,
                                 @RequestParam(required = false) String nextState,
                                 @RequestBody BiddingEvaluationDto command) {
        try {
            boolean nextStateBool = "true".equalsIgnoreCase(nextState);
            return ResponseUtils.handlerSuccess(biddingEvaluationService.update(companyId, actorId, id, command, false, nextStateBool));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestBody BiddingEvaluationDto command) {
        try {
            return ResponseUtils.handlerSuccess(biddingEvaluationService.create(companyId, actorId, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/package/details")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity packageDetails(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @RequestParam(required = false) List<String> biddingTypes,
                                         @RequestParam(required = false) List<Long> shoppingSectorIds,
                                         Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(biddingEvaluationService.packageDetails(companyId, actorId, biddingTypes, shoppingSectorIds, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/package/{code}/change-state")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity changeStatePackage(@RequestHeader("cid") Long companyId,
                                             @RequestHeader("uid") String actorId,
                                             @PathVariable String code,
                                             @RequestParam String state) {
        try {
            return ResponseUtils.handlerSuccess(biddingEvaluationService.changeStatePackage(companyId,code, state));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/list")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity list(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String actorId) {
        return ResponseUtils.handlerSuccess(biddingEvaluationService.list(companyId, actorId));
    }

    @GetMapping("/list-by-package/{packageCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity list(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String actorId,
                               @PathVariable("packageCode") String packageCode) {
        return ResponseUtils.handlerSuccess(biddingEvaluationService.listByPackageCode(companyId, packageCode));
    }

    @GetMapping("/summary/{packageCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity summary(@RequestHeader("cid") Long companyId,
                                  @RequestHeader("uid") String actorId,
                                  @PathVariable("packageCode") String packageCode) {
        return ResponseUtils.handlerSuccess(biddingEvaluationService.getSummaryByBiddingPackageCode(companyId, packageCode));
    }


    @GetMapping("/summary-list-item/{packageCode}/detail")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity summaryListItemDetail(@RequestHeader("cid") Long companyId,
                                                @RequestHeader("uid") String actorId,
                                                @PathVariable("packageCode") String packageCode) {
        return ResponseUtils.handlerSuccess(biddingEvaluationService.summaryListItemDetail(companyId, packageCode));
    }

    @GetMapping("/summary-list-item/{packageCode}/{refId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity summaryListItem(@RequestHeader("cid") Long companyId,
                                          @RequestHeader("uid") String actorId,
                                          @PathVariable("packageCode") String packageCode,
                                          @PathVariable("refId") String refId) {
        return ResponseUtils.handlerSuccess(biddingEvaluationService.getListEvaluationItemSummaryByBiddingPackageCode(companyId, packageCode, refId));
    }

    @GetMapping("/summary-list-criteria/{packageCode}/{refId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity summaryListCriteria(@RequestHeader("cid") Long companyId,
                                              @RequestHeader("uid") String actorId,
                                              @PathVariable("packageCode") String packageCode,
                                              @PathVariable("refId") String refId) {
        return ResponseUtils.handlerSuccess(biddingEvaluationService.getListEvaluationCriteriaSummaryByBiddingPackageCode(companyId, packageCode, refId));
    }

    @GetMapping("/get-by-package-and-vendor/{packageCode}/{vendorCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity list(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String actorId,
                               @PathVariable("packageCode") String packageCode,
                               @PathVariable("vendorCode") String vendorCode
    ) {
        return ResponseUtils.handlerSuccess(biddingEvaluationService.getByPackageCodeAndVendorCode(companyId, packageCode, vendorCode));
    }


//    @PostMapping("/search")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
//                                         @RequestHeader("uid") String actorId,
//                                         @RequestBody Map<String, Object> payload,
//                                         Pageable Pageable){
//        try{
//            return ResponseUtils.handlerSuccess(biddingEvaluationService.filter(companyId, actorId, payload, Pageable));
//        }catch (Exception ex){
//            return EbiddingResponse.handlerException(ex);
//        }
//    }

    @PostMapping("/sync-approve")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncApprove(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            biddingEvaluationService.syncApprove(cid, uid, request);
            biddingEvaluationService.checkLogError(request.toString(), "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if (request.get("data") != null) {
                biddingEvaluationService.checkLogError(request.toString(), ex.toString());
            } else {
                biddingEvaluationService.checkLogError("not data", "not data");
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
            biddingEvaluationService.syncReject(cid, uid, request);
            biddingEvaluationService.checkLogError(request.toString(), "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if (request.get("data") != null) {
                biddingEvaluationService.checkLogError(request.toString(), ex.toString());
            } else {
                biddingEvaluationService.checkLogError("not data", "not data");
            }
            return ResponseUtils.handlerException(ex);

        }
    }

    @PostMapping("/sync-awaiting")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncWaiting(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            biddingEvaluationService.syncWaiting(cid, uid, request);
            biddingEvaluationService.checkLogError(request.toString(), "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if (request.get("data") != null) {
                biddingEvaluationService.checkLogError(request.toString(), ex.toString());
            } else {
                biddingEvaluationService.checkLogError("not data", "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-awaiting-evaluation")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncAwaitingEvaluation(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            biddingEvaluationService.syncAwaitingEvaluation(cid, uid, request);
            biddingEvaluationService.checkLogError(request.toString(), "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if (request.get("data") != null) {
                biddingEvaluationService.checkLogError(request.toString(), ex.toString());
            } else {
                biddingEvaluationService.checkLogError("not data", "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity delete(
            @PathVariable Long id,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {
        return ResponseUtils.handlerSuccess(biddingEvaluationService.delete(id));
    }


}
