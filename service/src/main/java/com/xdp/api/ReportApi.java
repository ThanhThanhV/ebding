package com.xdp.api;

import com.xdp.dto.report_dto.contractor.VendorReportFilter;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.ReportService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/report")
public class ReportApi {
    final ReportService reportService;

    @GetMapping("vendor-export/{code}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity<?> exportVendorReport(@Parameter(description = "Id of Company") @RequestHeader Long cid,
                                                @Parameter(description = "Id of User") @RequestHeader String uid,
                                                @Parameter(description = "Bidding Package Code") @PathVariable String code,
                                                @RequestParam String type) throws Exception {
        return reportService.exportVendorReport(cid, uid, code, type);

    }

    @GetMapping("boq-bidding-package/{code}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity<?> exportBOQBiddingPackage(@Parameter(description = "Id of Company") @RequestHeader Long cid,
                                                     @Parameter(description = "Id of User") @RequestHeader String uid,
                                                     @Parameter(description = "Bidding Package Code") @PathVariable String code,
                                                     @RequestParam String type) throws Exception {
        return reportService.exportBOQBiddingPackage(cid, code, type);
    }

    @GetMapping("bidding-package-compare-prices/{code}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity<?> exportBiddingPackageComparePrice(@Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @PathVariable String code

    ) throws Exception {
        return ResponseUtils.handlerSuccess(reportService.exportBiddingPackageComparePrice(cid, uid, code));
    }

    @GetMapping("procurement-plan/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity<?> exportProcurementPlan(@Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @PathVariable Long id

    ) throws Exception {
        return ResponseUtils.handlerSuccess(reportService.exportProcurementPlan(cid, uid, id));
    }

    @GetMapping("procurement-request/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity<?> exportProcurementRequest(@Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @PathVariable Long id

    ) throws Exception {
        return ResponseUtils.handlerSuccess(reportService.exportProcurementRequest(cid, uid, id));
    }

    @GetMapping("bidding-package-approval/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity<?> exportBiddingPackageApproval(@Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @PathVariable Long id

    ) throws Exception {
        return ResponseUtils.handlerSuccess(reportService.exportBiddingPackageApproval(cid, uid, id));
    }
}
