package com.xdp.api;

import com.xdp.dto.ContractDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.ContractService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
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
            @RequestBody @Valid ContractDto payload,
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

    @PostMapping("/sync-approve")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncApprove(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            contractService.syncApprove(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-reject")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncReject(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            contractService.syncReject(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);

        }
    }

    @PostMapping("/sync-awaiting")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncAwaiting(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            contractService.syncWaiting(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-init")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncInit(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            contractService.syncInit(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-cancel/{id}")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncCancel(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            contractService.syncCancel(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
