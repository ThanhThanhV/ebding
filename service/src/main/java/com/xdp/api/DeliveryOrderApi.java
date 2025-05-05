package com.xdp.api;

import com.xdp.command.DeliveryOrderCommand;
import com.xdp.command.filter.DeliveryOrderFilter;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.DeliveryOrderService;
import com.xdp.utils.constant.EBidPermission;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
                                    @RequestBody DeliveryOrderFilter filter,
                                    Pageable pageable){
        try{
            return ResponseUtils.handlerSuccess(deliveryOrderService.search(companyId, filter,pageable));
        }catch (Exception ex){
            return EbiddingResponse.handlerException(ex);
        }
    }
}
