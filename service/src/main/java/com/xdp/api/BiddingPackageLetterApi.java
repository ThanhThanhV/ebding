package com.xdp.api;

import com.xdp.command.BpLetterCreateUpdateCommand;
import com.xdp.command.BpLetterCriteria;
import com.xdp.command.BpLetterStateCommand;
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
                                 @RequestBody @Valid BpLetterCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageLetterService.create(companyId, userId, command));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity update(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestBody @Valid BpLetterCreateUpdateCommand command, @PathVariable String id){
        try {
            return ResponseUtils.handlerSuccess(biddingPackageLetterService.update(companyId, userId, command, id));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PutMapping("/{id}/change-state")
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                      @PathVariable String id, @RequestBody BpLetterStateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageLetterService.changeState(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

//    @GetMapping("/bidding-package/{biddingPackageCode}/vendors")
//    public ResponseEntity filterVendorsInExtensionLetter(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
//                                                         @PathVariable String biddingPackageCode,
//                                                         @RequestParam(required = false) String state,
//                                                         @RequestParam(required = false) String type){
//        return ResponseUtils.handlerSuccess(biddingPackageLetterService.filterVendors(companyId, biddingPackageCode, state, type));
//    }
}
