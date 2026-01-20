package com.xdp.api;

import com.xdp.command.DeliveryOrderCommand;
import com.xdp.command.filter.DeliveryOrderFilter;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.DeliveryOrderService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/delivery-order")
public class DeliveryOrderApi {
    DeliveryOrderService deliveryOrderService;

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE})
    public ResponseEntity<?> create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestBody DeliveryOrderCommand command){
        try{
            return ResponseUtils.handlerSuccess(deliveryOrderService.create(companyId, actorId, command));
        }catch (Exception ex){
            return EbiddingResponse.handlerException(ex);
        }
    }
    @PutMapping
    @ActionMapping(action = {EBidPermission.CREATE})
    public ResponseEntity<?> update(@RequestHeader("cid") Long companyId,
                                    @RequestHeader("uid") String actorId,
                                    @RequestBody DeliveryOrderCommand command){
        try{
            return ResponseUtils.handlerSuccess(deliveryOrderService.update(companyId, actorId, command));
        }catch (Exception ex){
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/{id}/detail")
    @ActionMapping(action = {EBidPermission.VIEW})
    public ResponseEntity<?> create(@RequestHeader("cid") Long companyId,
                                    @PathVariable("id") Long id){
        try{
            return ResponseUtils.handlerSuccess(deliveryOrderService.getDetail(companyId, id));
        }catch (Exception ex){
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/search")
    @ActionMapping(action = {EBidPermission.CREATE})
    public ResponseEntity<?> search(@RequestHeader("cid") Long companyId,
                                    @RequestHeader("uid") String uid,
                                    @RequestBody DeliveryOrderFilter filter,
                                    Pageable pageable){
        try{
            return ResponseUtils.handlerSuccess(deliveryOrderService.search(companyId,uid, filter,pageable));
        }catch (Exception ex){
            return EbiddingResponse.handlerException(ex);
        }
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
            deliveryOrderService.syncApprove(cid, uid, request);
            deliveryOrderService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                deliveryOrderService.checkLogError(request.toString() , ex.toString());
            } else {
                deliveryOrderService.checkLogError("not data" , "not data");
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
            deliveryOrderService.syncReject(cid, uid, request);
            deliveryOrderService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                deliveryOrderService.checkLogError(request.toString() , ex.toString());
            } else {
                deliveryOrderService.checkLogError("not data" , "not data");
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
            deliveryOrderService.syncWaiting(cid, uid, request);
            deliveryOrderService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                deliveryOrderService.checkLogError(request.toString() , ex.toString());
            } else {
                deliveryOrderService.checkLogError("not data" , "not data");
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
            deliveryOrderService.syncCancel(cid, uid, request);
            deliveryOrderService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                deliveryOrderService.checkLogError(request.toString() , ex.toString());
            } else {
                deliveryOrderService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }
    @PutMapping("/cancel/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE})
    public ResponseEntity<?> cancel(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @PathVariable("id") Long id
    ) {
        try {
            return ResponseUtils.handlerSuccess(deliveryOrderService.cancelDeliveryOrder(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
