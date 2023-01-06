package com.xdp.api;

import com.xdp.bsr.response.BsrResponse;
import com.xdp.command.StateCreateCommand;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.State;
import com.xdp.service.StateService;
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
    public ResponseEntity createUnit(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @RequestBody StateCreateCommand unitCreateCommand) {
        try {
            return ResponseUtils.handlerSuccess(service.createNextState(unitCreateCommand));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }

    }

    @PutMapping("/update")
    public ResponseEntity updateUnit(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @RequestBody StateCreateCommand command) {
        return ResponseUtils.handlerSuccess(service.updateNextState(command));
    }


    @GetMapping("/next-states")
    public ResponseEntity getNextState(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @RequestParam String refId,
                                     @RequestParam String refType,
                                     @RequestParam String currentState) {

        return ResponseUtils.handlerSuccess(service.getNextState(refId, refType, currentState));
    }

//    @DeleteMapping("/delete/{id}")
//    public ResponseEntity deleteUnit(@RequestHeader("cid") Long cid,
//                                     @RequestHeader("uid") String uid,
//                                     @PathVariable("id") String id) {
//        return ResponseUtils.handlerSuccess(service.deleteUnit(cid, uid, id));
//    }


}
