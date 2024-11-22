package com.xdp.api;

import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.PushToSap;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/currency")
public class CurrencyApi {
    private final PushToSap pushToSapService;

    @GetMapping
    public ResponseEntity filter(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestParam(required = false) String query, @RequestParam(required = false) Integer status,
                                 Pageable pageable) {
        return ResponseUtils.handlerSuccess(pushToSapService.filterCurrency(companyId, userId, query, status, pageable));
    }
}
