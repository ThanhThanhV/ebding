package com.xdp.api;

import com.xdp.command.FilterTemplateGroupCommand;
import com.xdp.command.TemplateGroupCreateCommand;
import com.xdp.command.TemplateGroupUpdateCommand;
import com.xdp.command.TemplateUpdateCommand;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.TemplateGroup;
import com.xdp.service.TemplateGroupService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/template-group")
public class TemplateGroupApi extends BaseApi<TemplateGroup, String> {

    private final TemplateGroupService service;

    public TemplateGroupApi(TemplateGroupService service, TemplateGroupService templateGroupService) {
        super(service);
        this.service = service;
    }

    @GetMapping("/find")
    public ResponseEntity findTemplateGroup(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @RequestParam(value = "letter") String letter,
                                           @RequestParam(required = false) Integer status,
                                           Pageable pageable) {
        return ResponseUtils.handlerSuccess(service.findTemplateGroup(cid, uid, letter, status, pageable));
    }

    @PostMapping("/filter")
    public ResponseEntity filterTemplateGroup(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @RequestBody FilterTemplateGroupCommand command,
                                           Pageable pageable) {
        return ResponseUtils.handlerSuccess(service.filterTemplateGroup(cid, uid, command, pageable));
    }

    @PostMapping("/create")
    public ResponseEntity createTemplateGroup(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @RequestBody TemplateGroupCreateCommand command) {
        return ResponseUtils.handlerSuccess(service.createTemplateGroup(cid, uid, command));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity updateTemplateGroup(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @RequestBody TemplateGroupUpdateCommand command,
                                         @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(service.updateTemplateGroup(cid, uid, command, id));
    }

    @PutMapping("/change-state/{id}")
    public ResponseEntity changeStateTemplateGroup(@RequestHeader("cid") Long cid,
                                              @RequestHeader("uid") String uid,
                                              @RequestParam("state") String state,
                                              @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(service.changeStateTemplateGroup(cid, uid, id, state));
    }


}
