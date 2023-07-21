package com.xdp.api;


import com.xdp.command.EmailConfigCreateCommand;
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

    private final EmailConfigService service;

    public EmailConfigApi(EmailConfigService service) {
        super(service);
        this.service = service;
    }

    @GetMapping("/get-fields")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity getConfigByCode(@RequestHeader(value = "cid", required = false) Long cid,
                                          @RequestHeader(value = "uid", required = false) String uid,
                                          @RequestParam("application") String application,
                                          @RequestParam("tempCode") String tempCode,
                                          @RequestParam("tempAction") String tempAction
    ) {
        try {
            return ResponseUtils.handlerSuccess(service.getByApplicationTempCodeAndTempAction(cid, application, tempCode, tempAction));

        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/update-or-create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateOrCreate(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String userId,
                                         @RequestBody() EmailConfigCreateCommand command
    ) {
        try {
            return ResponseUtils.handlerSuccess(service.updateOrCreate(companyId, userId, command));

        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }


}
