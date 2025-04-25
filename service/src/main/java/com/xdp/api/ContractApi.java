package com.xdp.api;

import com.xdp.dto.ContractDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.ContractService;
import com.xdp.utils.constant.EBidPermission;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/contract")
public class ContractApi {

    private final ContractService contractService;

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(
            @RequestBody ContractDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) throws Exception {

        return ResponseUtils.handlerSuccess(contractService.create(companyId, userId, payload));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@PathVariable("id") Long id,
                                  @RequestHeader("uid") String uid,
                                  @RequestHeader("cid") Long companyId
    ) {
        return ResponseUtils.handlerSuccess(contractService.findOne(companyId, uid, id));
    }

    @PostMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity search(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestBody Map<String, Object> payload,
            Pageable pageable
    ) {
        return ResponseUtils.handlerSuccess(contractService.search(cid, uid, payload, pageable));
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(
            @PathVariable("id") Long id,
            @RequestBody ContractDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess(contractService.update(companyId, userId, id, payload));
    }

    @GetMapping("/get-all")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAll(
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess(contractService.getAll(companyId, userId));
    }
}
