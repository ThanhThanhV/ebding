package com.xdp.api;

import com.xdp.command.BpLetterCreateCommand;
import com.xdp.command.BpLetterCriteria;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingPackageLetterService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.text.ParseException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-package-letter")
public class BiddingPackageLetterApi {
    private final BiddingPackageLetterService biddingPackageLetterService;

    @GetMapping
    public ResponseEntity filter(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 BpLetterCriteria bpLetterCriteria, Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageLetterService.filter(companyId,
                    userId,
                    bpLetterCriteria,
                    pageable));

        } catch (ParseException parseException) {
            return ResponseUtils.handlerException(parseException);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                  @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(biddingPackageLetterService.findOne(companyId, userId, id));
    }

    @PostMapping
    public ResponseEntity create(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestBody @Valid BpLetterCreateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageLetterService.create(companyId, userId, command));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }
}
