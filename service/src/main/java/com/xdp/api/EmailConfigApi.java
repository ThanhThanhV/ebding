package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.EmailConfigCreateCommand;
import com.xdp.dto.EvaluationFormDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.EmailConfig;
import com.xdp.service.EmailConfigService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/email-config")
public class EmailConfigApi extends BaseApi<EmailConfig, String> {

    public final EmailConfigService service;

    public EmailConfigApi(EmailConfigService service) {
        super(service);
        this.service = service;
    }

    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createEmailConfig(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @RequestBody EmailConfigCreateCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(service.creatEmailConfig(cmd));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }

    }

    @PutMapping("/update")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity updateEmailConfig(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @RequestBody EmailConfigCreateCommand command) {
        return ResponseUtils.handlerSuccess(service.updateNextState(command));
    }

    @GetMapping("/get")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getALlProps(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @RequestParam String type,
                                      @RequestParam String refId,
                                      @RequestParam String refType) {
        return ResponseUtils.handlerSuccess(service.getALlProps(refId, refType, type));
    }

    @GetMapping("/props")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity test(@RequestHeader("cid") Long cid,
                               @RequestHeader("uid") String uid,
                               @RequestParam String type,
                               @RequestParam String refId,
                               @RequestParam String refType) {
        return ResponseUtils.handlerSuccess(service.getPropsById(refId, refType, type));
    }

    @GetMapping("/test1")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity test1(@RequestHeader("cid") Long cid,
                                @RequestHeader("uid") String uid,
                                @RequestParam String refId,
                                @RequestParam String refType) {
        EvaluationFormDto dto = new EvaluationFormDto();
        dto.setBiddingCode("GT-123");
        dto.setBiddingName("Goi thau 123");
        String template = "code: ${biddingCode} and name : ${biddingName}";
        return ResponseUtils.handlerSuccess(service.fillDataIntoTemplate(refId, refType, dto, template));
    }


//    @DeleteMapping("/delete/{id}")
//    public ResponseEntity deleteUnit(@RequestHeader("cid") Long cid,
//                                     @RequestHeader("uid") String uid,
//                                     @PathVariable("id") String id) {
//        return ResponseUtils.handlerSuccess(service.deleteUnit(cid, uid, id));
//    }


}
