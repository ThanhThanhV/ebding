package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.EmailTemplateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.EmailTemplate;
import com.xdp.service.EmailTemplateService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;


@RestController
@RequestMapping("/email-template")
public class EmailTemplateApi extends BaseApi<EmailTemplate, String> {

    public final EmailTemplateService service;

    public EmailTemplateApi(EmailTemplateService service) {
        super(service);
        this.service = service;
    }

    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createEmailConfig(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @RequestBody EmailTemplateCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(service.createEmailTemplate(cid, uid, cmd));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }

    }

    //lấy default theo mã chức năng
    @GetMapping("/default-by-code")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity defaultByCodeContent(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String userId,
                                               @RequestParam() String code) {
        return ResponseUtils.handlerSuccess(service.defaultContentTemplate(companyId, userId, code));
    }

    //lấy default theo nhóm email
    @GetMapping("/default-by-group")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity defaultByGroupContent(@RequestHeader("cid") Long companyId,
                                                @RequestHeader("uid") String userId,
                                                @RequestParam() String group) {
        return ResponseUtils.handlerSuccess(service.defaultContentGroupMail(companyId, userId, group));
    }

    @PutMapping("/update/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateEmailConfig(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @PathVariable("id") String id,
                                            @RequestBody EmailTemplateCommand command) {
        return ResponseUtils.handlerSuccess(service.updateEmailTemplate(cid, uid, id, command));
    }

    @GetMapping("/get-by-id/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getALlProps(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(service.getEmailTemplate(cid, uid, id));
    }

    @GetMapping("/all-template")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity test(@RequestHeader("cid") Long cid,
                               @RequestHeader("uid") String uid,
                               @RequestParam(name = "query",required = false) String query,
                               @RequestParam(required = false) Set<String> typeMail,
                               @RequestParam(required = false) Set<String> channel,
                               @RequestParam(required = false) Set<String> locale,
                               @RequestParam(required = false) Set<String> emailGroup,
                               @RequestParam(required = false) Integer status,
                               Pageable pageable
    ) {
        return ResponseUtils.handlerSuccess(service.getAllEmailTemplate(cid ,uid ,query ,status , typeMail, channel, locale, emailGroup, pageable));
    }

    @PutMapping("/change-status/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity test1(@RequestHeader("cid") Long cid,
                                @RequestHeader("uid") String uid,
                                @PathVariable("id") String id,
                                @RequestParam Integer status) {
        return ResponseUtils.handlerSuccess(service.deleteEmailTemplate(cid, uid, id, status));
    }


//    @DeleteMapping("/delete/{id}")
//    public ResponseEntity deleteUnit(@RequestHeader("cid") Long cid,
//                                     @RequestHeader("uid") String uid,
//                                     @PathVariable("id") String id) {
//        return ResponseUtils.handlerSuccess(service.deleteUnit(cid, uid, id));
//    }


}
