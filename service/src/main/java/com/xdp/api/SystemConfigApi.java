package com.xdp.api;

import com.xdp.command.EventTestCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EventService;
import com.xdp.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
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
}
