package com.xdp.api;

import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.VendorReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/vendor-report")
@RequiredArgsConstructor
public class VendorReportApi {
    private final VendorReportService vendorReportService;

    @PostMapping("filter")
    @ActionMapping(action = Permission.VIEW)
    public ResponseEntity filter(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody Map<String, Object> search,
                                 Pageable pageable)
    {
        try {
            return ResponseUtils.handlerSuccess(vendorReportService.filter(cid, uid, search, pageable));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = Permission.VIEW)
    public ResponseEntity findOne(@RequestHeader("cid") Long cid,
                                  @RequestHeader("uid") String uid,
                                  @PathVariable("id") String id)
    {
        try {
            return ResponseUtils.handlerSuccess(vendorReportService.findOne(cid, uid, id));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PostMapping("/export")
    public ResponseEntity<?> export(@RequestHeader("cid") Long cid,
                                  @RequestHeader("uid") String uid,
                                  @RequestPart(value = "search") Map<String, Object> search,
                                  @RequestPart(value = "file", required = false) MultipartFile file)
    {
        try {
            return vendorReportService.exportData(cid, uid, search, file);
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }
}
