package com.xdp.api;

import com.xdp.command.FilterTemplateGroupCommand;
import com.xdp.command.TemplateGroupCreateCommand;
import com.xdp.command.TemplateGroupUpdateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.TemplateGroup;
import com.xdp.service.TemplateGroupService;
import com.xdp.utils.constant.EBidPermission;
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

    @PostMapping("/find")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findTemplateGroup(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @RequestParam(value = "letter") String letter,
                                            @RequestBody FilterTemplateGroupCommand command,
                                            Pageable pageable) {
        return ResponseUtils.handlerSuccess(service.findTemplateGroup(cid, uid, letter, command, pageable));
    }

    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createTemplateGroup(@RequestHeader("cid") Long cid,
                                              @RequestHeader("uid") String uid,
                                              @RequestBody TemplateGroupCreateCommand command) {
        return ResponseUtils.handlerSuccess(service.createTemplateGroup(cid, uid, command));
    }

    @PutMapping("/update/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateTemplateGroup(@RequestHeader("cid") Long cid,
                                              @RequestHeader("uid") String uid,
                                              @RequestBody TemplateGroupUpdateCommand command,
                                              @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(service.updateTemplateGroup(cid, uid, command, id));
    }

}
