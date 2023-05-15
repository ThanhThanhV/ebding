package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.StateCreateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.State;
import com.xdp.service.StateService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/state")
public class StateApi extends BaseApi<State, String> {

    public final StateService service;

    public StateApi(StateService service) {
        super(service);
        this.service = service;
    }

    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity createUnit(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @RequestBody StateCreateCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(service.createNextState(cmd));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }

    }

    @PutMapping("/update")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity updateUnit(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @RequestBody StateCreateCommand command) {
        return ResponseUtils.handlerSuccess(service.updateNextState(command));
    }


    @GetMapping("/next-states")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity getNextState(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @RequestParam String refId,
                                     @RequestParam String refType,
                                     @RequestParam String currentState) {

        return ResponseUtils.handlerSuccess(service.getNextState(refId, refType, currentState));
    }

    @GetMapping("/states")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity getAllState(@RequestHeader("cid") Long cid,
                                       @RequestHeader("uid") String uid,
                                       @RequestParam String refId,
                                       @RequestParam String refType) {

        return ResponseUtils.handlerSuccess(service.getAllStates(refId, refType));
    }

//    @DeleteMapping("/delete/{id}")
//    public ResponseEntity deleteUnit(@RequestHeader("cid") Long cid,
//                                     @RequestHeader("uid") String uid,
//                                     @PathVariable("id") String id) {
//        return ResponseUtils.handlerSuccess(service.deleteUnit(cid, uid, id));
//    }


}
