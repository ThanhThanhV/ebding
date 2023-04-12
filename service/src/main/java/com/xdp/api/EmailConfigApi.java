package com.xdp.api;

import com.xdp.bsr.response.BsrResponse;
import com.xdp.command.EmailConfigCreateCommand;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.EmailConfig;
import com.xdp.service.EmailConfigService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/email-config ")
public class EmailConfigApi extends BaseApi<EmailConfig, String> {

    public final EmailConfigService service;

    public EmailConfigApi(EmailConfigService service) {
        super(service);
        this.service = service;
    }

    @PostMapping("/create")
    public ResponseEntity createEmailConfig(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @RequestBody EmailConfigCreateCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(service.createNextState(cmd));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }

    }

    @PutMapping("/update")
    public ResponseEntity updateEmailConfig(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @RequestBody EmailConfigCreateCommand command) {
        return ResponseUtils.handlerSuccess(service.updateNextState(command));
    }

    @GetMapping("/update")
    public ResponseEntity getALlProps(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @RequestParam String refId,
                                      @RequestParam String refType,
                                      @RequestBody EmailConfigCreateCommand command) {
        return ResponseUtils.handlerSuccess(service.getALlProps(refId, refType));
    }


//    @DeleteMapping("/delete/{id}")
//    public ResponseEntity deleteUnit(@RequestHeader("cid") Long cid,
//                                     @RequestHeader("uid") String uid,
//                                     @PathVariable("id") String id) {
//        return ResponseUtils.handlerSuccess(service.deleteUnit(cid, uid, id));
//    }


}
