package com.xdp.api;

import com.xdp.command.EventTestCommand;
import com.xdp.command.SystemConfigCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EventService;
import com.xdp.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/system-config")
public class SystemConfigApi {
    private final SystemConfigService systemConfigService;

    @GetMapping("")
    public ResponseEntity sendTest(@RequestHeader("cid") Long companyId,
                                   @RequestHeader("uid") String uid) {
        return ResponseUtils.handlerSuccess(systemConfigService.getData(companyId, uid));
    }

    @GetMapping("/get-by-id/{id}")
    public ResponseEntity getTemplateNotice(@RequestHeader("cid") Long companyId,
                                            @RequestHeader("uid") String uid,
                                            @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(systemConfigService.getTemplateNotice(companyId, uid, id));
    }

    @PostMapping("/create")
    public ResponseEntity createTemplateNotice(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String uid,
                                               @RequestBody SystemConfigCommand command) {
        return ResponseUtils.handlerSuccess(systemConfigService.createTemplateNotice(companyId, uid, command));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity updateTemplateNotice(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable("id") String id,
                                               @RequestBody SystemConfigCommand command) {
        return ResponseUtils.handlerSuccess(systemConfigService.updateTemplateNotice(companyId, uid, id, command));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deleteTemplateNotice(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(systemConfigService.deleteTemplateNotice(companyId, uid, id));
    }

    @GetMapping("/filter")
    public ResponseEntity filterTemplateNotice(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String uid,
                                               @RequestParam(required = false) String letter,
                                               Pageable pageable) {
        return ResponseUtils.handlerSuccess(systemConfigService.filterTemplateNotice(companyId, uid, letter, pageable));
    }


}
