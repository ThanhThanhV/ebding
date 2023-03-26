package com.xdp.api;

import com.xdp.command.BiddingReportCommand;
import com.xdp.command.DaReportCreateUpdateCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.DocumentAppraisalReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/document-appraisal-report")
public class DocumentAppraisalReportApi {
    private final DocumentAppraisalReportService documentAppraisalReportService;

    @PostMapping
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody @Valid DaReportCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(documentAppraisalReportService.create(companyId, userId, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable String id,
                                 @RequestBody @Valid DaReportCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(documentAppraisalReportService.update(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(documentAppraisalReportService.findOne(companyId, userId, id));
    }
}
