package com.xdp.api;

import com.xdp.command.EaCreateUpdateCommand;
import com.xdp.command.EaStateCommand;
import com.xdp.dto.CostEstimatingDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.CostEstimatingService;
import com.xdp.utils.constant.EBidPermission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/cost-estimating")
public class CostEstimatingApi {
    private final CostEstimatingService costEstimatingService;

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @PathVariable Long id){
        return ResponseUtils.handlerSuccess(costEstimatingService.detail(companyId, actorId, id));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @RequestBody CostEstimatingDto command){
        try{
            return ResponseUtils.handlerSuccess(costEstimatingService.create(companyId, actorId, command));
        }catch (Exception ex){
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @PathVariable Long id,
                                         @RequestBody CostEstimatingDto command){
        try{
            return ResponseUtils.handlerSuccess(costEstimatingService.update(companyId, actorId, id, command));
        }catch (Exception ex){
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/list")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity list(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId){
        return ResponseUtils.handlerSuccess(costEstimatingService.list(companyId, actorId));
    }

    @PostMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @RequestBody Map<String, Object> payload,
                                         Pageable Pageable){
        try{
            return ResponseUtils.handlerSuccess(costEstimatingService.filter(companyId, actorId, payload, Pageable));
        }catch (Exception ex){
            return EbiddingResponse.handlerException(ex);
        }
    }

//    @PutMapping("/{id}")
//    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
//    public ResponseEntity changeState(@RequestHeader("cid") Long companyId,
//                                      @RequestHeader("uid") String actorId,
//                                      @PathVariable String id,
//                                      @RequestBody EaStateCommand command) {
//        try {
//            return ResponseUtils.handlerSuccess(costEstimatingService.changeState(companyId, actorId, id, command));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
}
