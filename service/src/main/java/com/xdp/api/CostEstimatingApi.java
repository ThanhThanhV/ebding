//package com.xdp.api;
//
//import com.xdp.dto.CostEstimatingDto;
//import com.xdp.ebidding.response.EbiddingResponse;
//import com.xdp.lib.annotation.ActionMapping;
//import com.xdp.lib.utils.ResponseUtils;
//import com.xdp.policy.utils.Permission;
//import com.xdp.service.CostEstimatingService;
//import com.xdp.utils.constant.EBidPermission;
//import io.swagger.v3.oas.annotations.Parameter;
//import io.swagger.v3.oas.annotations.enums.ParameterIn;
//import io.swagger.v3.oas.annotations.media.Schema;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//
//@RestController
//@RequiredArgsConstructor
//@RequestMapping("/cost-estimating")
//public class CostEstimatingApi {
//    private final CostEstimatingService costEstimatingService;
//
//    @GetMapping("/{id}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
//                                  @RequestHeader("uid") String actorId,
//                                  @PathVariable Long id) {
//        return ResponseUtils.handlerSuccess(costEstimatingService.detail(companyId, actorId, id));
//    }
//
//    @PostMapping
//    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
//    public ResponseEntity create(@RequestHeader("cid") Long companyId,
//                                 @RequestHeader("uid") String actorId,
//                                 @RequestBody CostEstimatingDto command) {
//        try {
//            return ResponseUtils.handlerSuccess(costEstimatingService.create(companyId, actorId, command));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @PutMapping("/{id}")
//    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
//    public ResponseEntity update(@RequestHeader("cid") Long companyId,
//                                 @RequestHeader("uid") String actorId,
//                                 @PathVariable Long id,
//                                 @RequestBody CostEstimatingDto command) {
//        try {
//            return ResponseUtils.handlerSuccess(costEstimatingService.update(companyId, actorId, id, command));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @GetMapping("update-bp-items/{id}")
//    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
//    public ResponseEntity updateCostEstimateBP(@RequestHeader("cid") Long companyId,
//                                               @RequestHeader("uid") String actorId,
//                                               @PathVariable Long id) {
//        try {
//            return ResponseUtils.handlerSuccess(costEstimatingService.updateCostEstimateBP(companyId, actorId, id));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @GetMapping("/list")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity list(@RequestHeader("cid") Long companyId,
//                               @RequestHeader("uid") String actorId) {
//        return ResponseUtils.handlerSuccess(costEstimatingService.list(companyId, actorId));
//    }
//
//    @PostMapping("/search")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
//                                 @RequestHeader("uid") String actorId,
//                                 @RequestBody Map<String, Object> payload,
//                                 Pageable Pageable) {
//        try {
//            return ResponseUtils.handlerSuccess(costEstimatingService.filter(companyId, actorId, payload, Pageable));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
////    @PutMapping("/{id}")
////    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
////    public ResponseEntity changeState(@RequestHeader("cid") Long companyId,
////                                      @RequestHeader("uid") String actorId,
////                                      @PathVariable String id,
////                                      @RequestBody EaStateCommand command) {
////        try {
////            return ResponseUtils.handlerSuccess(costEstimatingService.changeState(companyId, actorId, id, command));
////        } catch (Exception ex) {
////            return EbiddingResponse.handlerException(ex);
////        }
////    }
//
//    @PostMapping("/sync-approve")
//    @ActionMapping(action = Permission.UPDATE)
//    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
//            , schema = @Schema(implementation = String.class))
//    protected ResponseEntity syncApprove(
//            @Parameter(description = "Id of Company") @RequestHeader Long cid
//            , @Parameter(description = "Id of User") @RequestHeader String uid
//            , @RequestBody Map<String, Object> request) {
//        try {
//            costEstimatingService.syncApprove(cid, uid, request);
//            costEstimatingService.checkLogError(request.toString(), "success");
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            if (request.get("data") != null) {
//                costEstimatingService.checkLogError(request.toString(), ex.toString());
//            } else {
//                costEstimatingService.checkLogError("not data", "not data");
//            }
//            return ResponseUtils.handlerException(ex);
//        }
//    }
//
//    @PostMapping("/sync-reject")
//    @ActionMapping(action = Permission.UPDATE)
//    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
//            , schema = @Schema(implementation = String.class))
//    protected ResponseEntity syncReject(
//            @Parameter(description = "Id of Company") @RequestHeader Long cid
//            , @Parameter(description = "Id of User") @RequestHeader String uid
//            , @RequestBody Map<String, Object> request) {
//        try {
//            costEstimatingService.syncReject(cid, uid, request);
//            costEstimatingService.checkLogError(request.toString(), "success");
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            if (request.get("data") != null) {
//                costEstimatingService.checkLogError(request.toString(), ex.toString());
//            } else {
//                costEstimatingService.checkLogError("not data", "not data");
//            }
//            return ResponseUtils.handlerException(ex);
//
//        }
//    }
//
//    @PostMapping("/sync-waiting")
//    @ActionMapping(action = Permission.UPDATE)
//    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
//            , schema = @Schema(implementation = String.class))
//    protected ResponseEntity syncWaiting(
//            @Parameter(description = "Id of Company") @RequestHeader Long cid
//            , @Parameter(description = "Id of User") @RequestHeader String uid
//            , @RequestBody Map<String, Object> request) {
//        try {
//            costEstimatingService.syncWaiting(cid, uid, request);
//            costEstimatingService.checkLogError(request.toString(), "success");
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            if (request.get("data") != null) {
//                costEstimatingService.checkLogError(request.toString(), ex.toString());
//            } else {
//                costEstimatingService.checkLogError("not data", "not data");
//            }
//            return ResponseUtils.handlerException(ex);
//        }
//    }
//
//    @DeleteMapping("/{id}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity delete(
//            @PathVariable Long id,
//            @RequestHeader("uid") String userId,
//            @RequestHeader("cid") Long companyId) {
//        return ResponseUtils.handlerSuccess(costEstimatingService.delete(id));
//    }
//
//
//}
