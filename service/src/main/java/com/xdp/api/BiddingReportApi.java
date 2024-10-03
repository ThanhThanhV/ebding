package com.xdp.api;

import com.xdp.command.BiddingReportCommand;
import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.command.BpLetterCriteria;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.BiddingReportService;
import com.xdp.service.BidsOpenReportService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-report")
public class BiddingReportApi {
    private final BiddingReportService biddingReportService;

    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestParam(required = false) String query,
                                 @RequestParam(required = false) List<String> biddingPackageCode,
                                 @RequestParam(required = false) List<String> state,
                                 @RequestParam(required = false) List<String> biddingType,
                                 @RequestParam(required = false) List<String> vendorSelectionMethod,
                                 @RequestParam(required = false) List<String> contractType,
                                 @RequestParam(required = false) List<String> type,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(biddingReportService.filter(
                    companyId, userId, query, biddingPackageCode, state, biddingType, vendorSelectionMethod,
                    contractType, type, pageable));

        } catch (ParseException parseException) {
            return ResponseUtils.handlerException(parseException);
        }
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody @Valid BiddingReportCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingReportService.create(companyId, userId, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable String id,
                                 @RequestBody @Valid BiddingReportCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingReportService.update(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                  @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(biddingReportService.detail(companyId, userId, id));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity delete(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) throws Exception {
        return ResponseUtils.handlerSuccess(biddingReportService.deleteByuuId(id));
    }

    @GetMapping("/by-package/{code}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByPackage(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("code") String code,
                                 @RequestParam(required = true) String vendorSelectionMethod) throws Exception {
        return ResponseUtils.handlerSuccess(biddingReportService.getByPackage(companyId, userId, code, vendorSelectionMethod));
    }

    @PostMapping("/change-state/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeStateBiddingDocument(@RequestHeader("cid") Long cid,
                                                     @RequestHeader("uid") String uid,
                                                     @PathVariable(value = "id") String id,
                                                     @RequestParam() String state) {
        try {
            return ResponseUtils.handlerSuccess(biddingReportService.changeState(cid, uid, id, state));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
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
            biddingReportService.syncApprove(cid, uid, request);
            biddingReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                biddingReportService.checkLogError(request.toString() , ex.toString());
            } else {
                biddingReportService.checkLogError("not data" , "not data");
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
            biddingReportService.syncReject(cid, uid, request);
            biddingReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                biddingReportService.checkLogError(request.toString() , ex.toString());
            } else {
                biddingReportService.checkLogError("not data" , "not data");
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
            biddingReportService.syncWaiting(cid, uid, request);
            biddingReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                biddingReportService.checkLogError(request.toString() , ex.toString());
            } else {
                biddingReportService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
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
            biddingReportService.syncCancel(cid, uid, request);
            biddingReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            biddingReportService.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }
}
