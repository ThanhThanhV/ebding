package com.xdp.api;

import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.PurchaseRequisitionService;
import com.xdp.service.PushToSap;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/employee")
public class EmployeeApi {
    private final PurchaseRequisitionService purchaseRequisitionService;
    private final PushToSap push;

    @GetMapping("/filter")
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                             @RequestHeader("uid") String userId,
                                             @RequestParam(required = false) List<String> code) {

        return ResponseUtils.handlerSuccess(push.getListEmployee(userId, companyId, code));
    }
}
