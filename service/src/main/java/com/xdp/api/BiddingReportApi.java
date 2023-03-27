package com.xdp.api;

import com.xdp.command.BiddingReportCommand;
import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.command.BpLetterCriteria;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingReportService;
import com.xdp.service.BidsOpenReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.text.ParseException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-report")
public class BiddingReportApi {
    private final BiddingReportService biddingReportService;

    @GetMapping
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(biddingReportService.filter(companyId, userId, pageable));

        } catch (ParseException parseException) {
            return ResponseUtils.handlerException(parseException);
        }
    }

    @PostMapping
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
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                  @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(biddingReportService.detail(companyId, userId, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) throws Exception {
        return ResponseUtils.handlerSuccess(biddingReportService.delete(id, userId, companyId));
    }
}
