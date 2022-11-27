package com.xdp.api;

import com.xdp.command.TemplateCreateCommand;
import com.xdp.command.TemplateUpdateCommand;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.Template;
import com.xdp.service.TemplateService;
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

    @GetMapping("/get-by-group/{id}")
    public ResponseEntity getTemplateByGroupId(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(service.getTemplateByGroupId(cid, uid, id));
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

    @DeleteMapping("/delete/{id}")
    public String deleteTemplate(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @PathVariable("id") String id) {
        service.deleteTemplate(cid, uid, id);
        return "Xóa thành công";
    }

    @PutMapping("/change-state/{id}")
    public ResponseEntity changeStateTemplate(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(service.changeStateTemplate(cid, uid, id));
    }

    @PutMapping("/check-state/{id}")
    public ResponseEntity checkStateTemplate(@RequestHeader("cid") Long cid,
                                              @RequestHeader("uid") String uid,
                                              @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(service.checkStateTemplate(cid, uid, id));
    }
}
