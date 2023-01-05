package com.xdp.api;

import com.xdp.command.FilterTemplateCommand;
import com.xdp.command.TemplateCreateCommand;
import com.xdp.command.TemplateFindByConditionCommand;
import com.xdp.command.TemplateUpdateCommand;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.Template;
import com.xdp.service.TemplateService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/template")
public class TemplateApi extends BaseApi<Template, String> {

    public final TemplateService service;

    public TemplateApi(TemplateService service, TemplateService templateService) {
        super(service);
        this.service = service;
    }

    @PostMapping("/get-by-group")
    public ResponseEntity getTemplateByGroupId(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @RequestBody FilterTemplateCommand command,
                                               Pageable pageable) {
        return ResponseUtils.handlerSuccess(service.getTemplateByGroupId(cid, uid, command, pageable));
    }

    @PostMapping("/create")
    public ResponseEntity createTemplate(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @RequestBody TemplateCreateCommand command) {
        return ResponseUtils.handlerSuccess(service.createTemplate(cid, uid, command));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity updateTemplate(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @RequestBody TemplateUpdateCommand command,
                                         @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(service.updateTemplate(cid, uid, command, id));
    }

    @PutMapping("/check-state/{id}")
    public ResponseEntity checkStateTemplate(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(service.checkStateTemplate(cid, uid, id));
    }

    @PostMapping("/find-by-conditions")
    public ResponseEntity findByConditions(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @RequestBody TemplateFindByConditionCommand command) {
        return ResponseUtils.handlerSuccess(service.findByCondtions(cid, uid, command));
    }
}
