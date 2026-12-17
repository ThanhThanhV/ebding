package com.xdp.api;

import com.xdp.dto.*;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.ProcurementRequestReportService;
import com.xdp.service.ProcurementRequestService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/procurement-request")
public class ProcurementRequestApi {
    private final ProcurementRequestService service;
    private final ProcurementRequestReportService reportService;
    private final com.xdp.service.ProcurementEstimateComparisonReportService estimateComparisonReportService;
    private final com.xdp.service.erp.ProcurementRequestScmSyncService scmSyncService;

    /**
     * Đồng bộ tay YCMS đã duyệt sang PR scm-po (công ty bật tích hợp PO-GR) — dùng khi lần tự động sau duyệt lỗi.
     * PR scm-po khoá theo mã YCMS nên gọi lại không sinh PR trùng.
     */
    @PostMapping("/{id}/sync-scm")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity syncScm(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @PathVariable("id") Long id) {
        try {
            return ResponseUtils.handlerSuccess(scmSyncService.syncManual(cid, uid, id));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    // Báo cáo so sánh giá trị dự toán và thực tế theo yêu cầu mua sắm
    @PostMapping("/reports/estimate-comparison")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity getEstimateComparisonReport(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid,
            @RequestBody(required = false) ProcurementEstimateComparisonRequest request) {
        try {
            return ResponseUtils.handlerSuccess(estimateComparisonReportService.report(cid, request));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    // Xuất toàn bộ báo cáo so sánh dự toán và thực tế (không theo trang): exportType = excel | pdf
    @PostMapping("/reports/estimate-comparison/export-data")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity exportEstimateComparisonReport(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid,
            @RequestPart(value = "jsonData") String jsonData,
            @RequestPart(value = "exportType") String exportType) {
        try {
            return estimateComparisonReportService.export(cid, uid, jsonData, exportType);
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity create(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @RequestBody ProcurementRequestDto payload) throws Exception {
        return ResponseUtils.handlerSuccess(service.create(payload, uid, cid));
    }

    @PostMapping("/check-integration")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity checkIntegration(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @RequestBody ProcurementRequestDto payload) throws Exception {
        return ResponseUtils.handlerSuccess(service.checkIntegration(cid, uid, payload));
    }

    @PutMapping("/cancel-integration/{id}")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity checkIntegration(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @PathVariable("id") Long id) throws Exception {
        return ResponseUtils.handlerSuccess(service.cancelIntegration(cid, uid, id));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity getDetail(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @PathVariable("id") Long id) {
        return ResponseUtils.handlerSuccess(service.getDetail(cid, id));
    }

    @GetMapping("/find-by-code/{code}")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity findByCode(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @PathVariable("code") String code) {
        return ResponseUtils.handlerSuccess(service.findByCode(cid, code));
    }

    @GetMapping("/get-all")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity getAll(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid) {
        return ResponseUtils.handlerSuccess(service.getAll(cid));
    }

    @PutMapping("/{id}/usage-state")
    @ActionMapping(action = { EBidPermission.UPDATE, EBidPermission.ADMIN })
    public ResponseEntity updateUsageState(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @PathVariable("id") Long id,
            @RequestParam("usageState") String usageState) {
        return ResponseUtils.handlerSuccess(service.updateUsageState(cid, uid, id, usageState));
    }

    @GetMapping("/{id}/purchase-orders")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity getPurchaseOrderSummary(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @PathVariable("id") Long id) {
        return ResponseUtils.handlerSuccess(service.getPurchaseOrderSummary(cid, id));
    }

    @GetMapping("/get-list-with-filter")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity getAllWithPrType(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestBody ProcurementRequestDto payload) {
        return ResponseUtils.handlerSuccess(service.getListWithFilter(cid, payload.getPrType()));
    }

    @PutMapping("/{id}")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity update(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @RequestBody ProcurementRequestDto payload) throws Exception {
        return ResponseUtils.handlerSuccess(service.update(payload, cid, uid));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity delete(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @PathVariable Long id) {

        return ResponseUtils.handlerSuccess(service.delete(id, cid));
    }

    @PostMapping("/search")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity search(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestBody ProcurementRequestSearchDto searchDto,
            Pageable pageable) {
        return ResponseUtils.handlerSuccess(service.search(searchDto, cid, uid, pageable));
    }

    @PostMapping("/action/attachment")
    @ActionMapping(action = Permission.UPDATE)
    protected ResponseEntity<?> action(@RequestHeader Long cid
            , @RequestHeader String uid
            , @RequestBody Map<String, Object> data) {
        try {
            return ResponseUtils.handlerSuccess(service.actionAttachment(cid, uid, data));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
    /**
     * Dữ liệu điền file đính kèm "Đề nghị mua hàng hóa, dịch vụ" (MB.01/QT-MH.03).
     */
    @PostMapping("/action/attachment-purchase")
    @ActionMapping(action = Permission.UPDATE)
    protected ResponseEntity<?> actionAttachmentPurchase(@RequestHeader Long cid
            , @RequestHeader String uid
            , @RequestBody Map<String, Object> data) {
        try {
            return ResponseUtils.handlerSuccess(service.actionAttachmentPurchase(cid, uid, data));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
    @PostMapping("/search-by-ids")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity searchByIds(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestBody List<Long> ids) {
        return ResponseUtils.handlerSuccess(service.searchByIds(cid, uid, ids));
    }

    @PostMapping("/sync-approve")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key", schema = @Schema(implementation = String.class))
    protected ResponseEntity syncApprove(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid,
            @RequestBody Map<String, Object> request) {
        try {
            service.syncApprove(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-completed")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key", schema = @Schema(implementation = String.class))
    protected ResponseEntity syncComplete(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid,
            @RequestBody Map<String, Object> request) {
        try {
            service.syncComplete(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-reject")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key", schema = @Schema(implementation = String.class))
    protected ResponseEntity syncReject(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid,
            @RequestBody Map<String, Object> request) {
        try {
            service.syncReject(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);

        }
    }

    @PostMapping("/sync-waiting")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key", schema = @Schema(implementation = String.class))
    protected ResponseEntity syncWaiting(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid,
            @RequestBody Map<String, Object> request) {
        try {
            service.syncWaiting(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-cancel")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key", schema = @Schema(implementation = String.class))
    protected ResponseEntity syncCancel(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid,
            @RequestBody Map<String, Object> request) {
        try {
            service.syncCancel(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/reports/budget-utilization")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity getBudgetUtilizationReport(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid,
            @RequestBody BudgetReportRequest request) {
        try {
            List<BudgetReportResponse> result = reportService.getBudgetUtilizationReport(
                    cid,
                    request.getDepartmentId(),
                    request.getYear());
            return ResponseUtils.handlerSuccess(result);
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/reports/budget-utilization/export-data")
    @ActionMapping(action = Permission.VIEW)
    public ResponseEntity<?> exportBudgetUtilization(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestPart(value = "jsonData") String jsonData,
            @RequestPart(value = "exportType") String exportType) {
        try {
            return reportService.exportBudgetUtilization(cid, uid, jsonData, exportType);
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PostMapping("/reports/procurement-summary")
    @ActionMapping(action = { EBidPermission.VIEW, EBidPermission.ADMIN })
    public ResponseEntity getProcurementSummaryReport(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid,
            @RequestBody ProcurementRequestReportRequest request) {
        try {
            return ResponseUtils.handlerSuccess(
                    reportService.generateProcurementSummaryReport(cid, request));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/reports/procurement-summary/export-data")
    @ActionMapping(action = Permission.VIEW)
    public ResponseEntity<?> exportProcurementSummary(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestPart(value = "jsonData") String jsonData,
            @RequestPart(value = "exportType") String exportType) {
        try {
            return reportService.exportProcurementSummary(cid, uid, jsonData, exportType);
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PostMapping("/report-detail")
    @ActionMapping(action = Permission.VIEW)
    protected ResponseEntity getReportDetail(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid, @RequestBody ReportSearchDto request) {
        try {
            var result = service.getReportDetail(cid, request);
            return ResponseUtils.handlerSuccess(result);
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/report-detail/export-data")
    @ActionMapping(action = Permission.VIEW)
    public ResponseEntity exportReportDetail(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid,
            @RequestPart(value = "jsonData") String jsonData,
            @RequestPart(value = "exportType") String exportType) {
        try {
            return service.exportReportDetail(cid, uid, jsonData, exportType);
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PostMapping("/send-email/{id}")
    @ActionMapping(action = Permission.VIEW)
    public ResponseEntity sendEmail(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid, @RequestBody EmailSendDto dto,
            @PathVariable("id") Long id) {
        try {

            return ResponseUtils.handlerSuccess(service.sendEmailInvite(dto, cid, uid, id));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @GetMapping("/export-template")
    @ActionMapping(action = Permission.VIEW)
    public ResponseEntity export(@RequestHeader("cid") Long companyId,
            @RequestHeader("uid") String userId,
            @RequestParam(value = "optional", defaultValue = "", required = false) String optional,
            @RequestParam(value = "isNotCurrency", defaultValue = "false", required = false) Boolean isNotCurrency)
            throws Exception {
        try {
            return service.exportTemplate(companyId, optional, isNotCurrency);
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

}
