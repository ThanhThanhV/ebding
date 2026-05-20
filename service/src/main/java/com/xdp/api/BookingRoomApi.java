package com.xdp.api;

import com.xdp.command.BiddingReportCommand;
import com.xdp.command.BookingRoomCreateOrUpdateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.BookingRoom;
import com.xdp.model.Document;
import com.xdp.service.BookingRoomService;
import com.xdp.service.RequestHistoryService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.Instant;
import java.util.HashMap;

@RestController
@RequestMapping("/booking-room")
public class BookingRoomApi {
    private final BookingRoomService bookingRoomService;

    public BookingRoomApi(BookingRoomService service) {
        this.bookingRoomService = service;
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.BOOKING, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody @Valid BookingRoomCreateOrUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(bookingRoomService.create(companyId, userId, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable String id,
                                 @RequestBody @Valid BookingRoomCreateOrUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(bookingRoomService.update(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
    @PostMapping("/{id}/cancel")
    @ActionMapping(action = {EBidPermission.CANCEL, EBidPermission.ADMIN})
    public ResponseEntity cancel(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable String id,
                                 @RequestBody @Valid HashMap<String, String> command) {
        try {
            return ResponseUtils.handlerSuccess(bookingRoomService.cancel(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(bookingRoomService.detail(companyId, userId, id));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity delete(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) throws Exception {
        return ResponseUtils.handlerSuccess(bookingRoomService.delete(id, userId, companyId));
    }

    @PostMapping("/{id}/request")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity requestToEOffice(@RequestHeader("cid") Long companyId,
                                           @RequestHeader("uid") String userId,
                                           @PathVariable("id") String id) {
        try {
            return ResponseUtils.handlerSuccess(bookingRoomService.requestToEOffice(companyId, userId, id));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
    @GetMapping("/get-last-by-package/{code}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getLastByPackage(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("code") String code) {
        return ResponseUtils.handlerSuccess(bookingRoomService.getLastByPackage(companyId, userId, code));
    }
    @GetMapping("/get-calandar-in-day")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getCalendarInDay(@RequestHeader("cid") Long companyId,
                                           @RequestHeader("uid") String userId,
                                           @RequestParam(required = false) String inDate,
                                           @RequestParam(required = true) String roomCode) {
        return ResponseUtils.handlerSuccess(bookingRoomService.getCalendarInDay(companyId, userId, roomCode, inDate));
    }
}

