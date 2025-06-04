package com.xdp.api;


import com.xdp.dto.SupplierEvaluationDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.AttachmentService;
import com.xdp.service.SupplierPreQualificationFormService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/form")
public class SupplierPreQualificationFormApi {

    SupplierPreQualificationFormService service;
    AttachmentService attachmentService;

    @PostMapping("create")
    @ActionMapping(action = Permission.CREATE)
    @Parameter(
            in = ParameterIn.HEADER,
            description = "Addition Key to bypass authen",
            name = "key",
            schema = @Schema(implementation = String.class)
    )
    ResponseEntity<?> create(
            @RequestHeader("cid") Long cid,
            @RequestHeader(value = "uid", required = false) String uid,
            @Parameter(description = "Param File") @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @Parameter(description = "Param Json Data") @RequestPart(value = "jsonData") String jsonData
    ) {
        try {
            return ResponseUtils.handlerSuccess(service.create(jsonData, files, cid));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = Permission.VIEW)
    @Parameter(
            in = ParameterIn.HEADER,
            description = "Addition Key to bypass authen",
            name = "key",
            schema = @Schema(implementation = String.class)
    )
    ResponseEntity<?> getDetail(@PathVariable("id") Long id
    ) {
        try {
            return ResponseUtils.handlerSuccess(service.getDetailById(id));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PostMapping("search")
    @ActionMapping(action = Permission.VIEW)
    @Parameter(
            in = ParameterIn.HEADER,
            description = "Addition Key to bypass authen",
            name = "key",
            schema = @Schema(implementation = String.class)
    )
    ResponseEntity<?> search(@RequestBody Map<String, Object> request,
                             @Parameter(description = "Id of Company") @RequestHeader Long cid,
                             @Parameter(description = "Id of User") @RequestHeader String uid,
                             Pageable pageable
    ) {
        try {
            return ResponseUtils.handlerSuccess(service.filter(request,cid, pageable));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PostMapping("change-state")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(
            in = ParameterIn.HEADER,
            description = "Addition Key to bypass authen",
            name = "key",
            schema = @Schema(implementation = String.class)
    )
    ResponseEntity<?> changeState(@RequestBody Map<String, Object> payload) {
        try {
            return ResponseUtils.handlerSuccess(service.changeState(payload));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }


    @GetMapping("/attachments/{id}")
    @ActionMapping(action = Permission.VIEW)
    @Parameter(
            in = ParameterIn.HEADER,
            description = "Addition Key to bypass authen",
            name = "key",
            schema = @Schema(implementation = String.class)
    )
    ResponseEntity<?> getAttachments(@PathVariable("id") String id
    ) {
        try {
            return attachmentService.getAttachmentByRefId(id);
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PostMapping("/{supplierPQFId}/evaluate")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity supplierEvaluation(@RequestHeader("cid") Long companyId,
                                             @RequestHeader("uid") String userId,
                                             @PathVariable("supplierPQFId") Long supplierPQFId,
                                             @RequestBody List<SupplierEvaluationDto> request) {
        try {
            return ResponseUtils.handlerSuccess(service.supplierEvaluation(companyId, userId, supplierPQFId, request));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }


    @GetMapping("/{supplierPQFId}/evaluate")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity getSupplierEvaluation(@RequestHeader("cid") Long companyId,
                                                @RequestHeader("uid") String userId,
                                                @PathVariable("supplierPQFId") Long supplierPQFId) {
        try {
            return ResponseUtils.handlerSuccess(service.getSupplierEvaluation(companyId, userId, supplierPQFId));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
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
            service.syncApprove(cid, uid, request);
            service.checkLogError(request.toString(), "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if (request.get("data") != null) {
                service.checkLogError(request.toString(), ex.toString());
            } else {
                service.checkLogError("not data", "not data");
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
            service.syncReject(cid, uid, request);
            service.checkLogError(request.toString(), "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if (request.get("data") != null) {
                service.checkLogError(request.toString(), ex.toString());
            } else {
                service.checkLogError("not data", "not data");
            }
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
            service.syncWaiting(cid, uid, request);
            service.checkLogError(request.toString(), "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if (request.get("data") != null) {
                service.checkLogError(request.toString(), ex.toString());
            } else {
                service.checkLogError("not data", "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-evaluation")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncEvaluation(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncEvaluation(cid, uid, request);
            service.checkLogError(request.toString(), "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if (request.get("data") != null) {
                service.checkLogError(request.toString(), ex.toString());
            } else {
                service.checkLogError("not data", "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }
}
