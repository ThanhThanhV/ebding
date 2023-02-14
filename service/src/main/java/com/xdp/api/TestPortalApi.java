package com.xdp.api;

import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.DocumentService;
import com.xdp.service.PolicyAndDeployService;
import com.xdp.service.TestPortalService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
public class TestPortalApi {
    private final TestPortalService testPortalService;

    public TestPortalApi(TestPortalService _service) {
        this.testPortalService = _service;
    }

    @GetMapping(value = "/test-switch-cid")
    public ResponseEntity testSwitchCid(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(testPortalService.testSwitchCid(cid, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
