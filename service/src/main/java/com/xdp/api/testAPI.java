package com.xdp.api;

import com.xdp.lib.utils.ResponseUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
    @RequestMapping("/request-log")
public class testAPI {

    @GetMapping(value = "/test-api")
    public String test(@RequestHeader("cid") Long cid,
                       @RequestHeader("uid") String uid) {
        return "test API";
    }

}