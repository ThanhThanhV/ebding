package com.xdp.api;

import com.xdp.dto.ProcurementPlanDto;
import com.xdp.dto.ProcurementPlanSearchDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.ProcurementPlanService;
import com.xdp.utils.constant.EBidPermission;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/procurement-plan")
@Transactional
public class ProcurementPlanApi {

    private final ProcurementPlanService procurementPlanService;

    @PostMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity createProcurementPlan(
            @RequestBody ProcurementPlanDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) throws Exception {

        return ResponseUtils.handlerSuccess( procurementPlanService.createProcurementPlan(payload, userId, companyId));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDetail(@PathVariable("id") Long id,
                                  @RequestHeader("cid") Long companyId
                                  ) {
        return ResponseUtils.handlerSuccess(procurementPlanService.getDetail(id, companyId));
    }

    @PostMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity search(
            @RequestHeader("cid") Long cid,
            @RequestBody ProcurementPlanSearchDto searchDto,
            Pageable pageable
    ) {
        return ResponseUtils.handlerSuccess(procurementPlanService.search(searchDto, cid , pageable));
    }

    @PutMapping("")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity update(
            @RequestBody ProcurementPlanDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess( procurementPlanService.updateProcurementPlan(payload, userId, companyId));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity delete(
            @PathVariable Long id,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess( procurementPlanService.delete(id));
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
            procurementPlanService.syncApprove(cid, uid, request);
            procurementPlanService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                procurementPlanService.checkLogError(request.toString() , ex.toString());
            } else {
                procurementPlanService.checkLogError("not data" , "not data");
            }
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
            procurementPlanService.syncReject(cid, uid, request);
            procurementPlanService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                procurementPlanService.checkLogError(request.toString() , ex.toString());
            } else {
                procurementPlanService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);

        }
    }

    @PostMapping("/sync-waiting")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncWaiting(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            procurementPlanService.syncWaiting(cid, uid, request);
            procurementPlanService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                procurementPlanService.checkLogError(request.toString() , ex.toString());
            } else {
                procurementPlanService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/get-all")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAll(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid
    ) {
        return ResponseUtils.handlerSuccess(procurementPlanService.getAll(cid));
    }

    @PostMapping("/sync-cancel")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncCancel(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            procurementPlanService.syncCancel(cid, uid, request);
            procurementPlanService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                procurementPlanService.checkLogError(request.toString() , ex.toString());
            } else {
                procurementPlanService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/test")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncCancel(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid) {
            procurementPlanService.processHandleData();
            return ResponseUtils.handlerSuccess();

    }
}
