package com.xdp.api;

import com.xdp.command.BiddingReportCommand;
import com.xdp.command.BookingRoomCreateOrUpdateCommand;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.BookingRoom;
import com.xdp.model.Document;
import com.xdp.service.BookingRoomService;
import com.xdp.service.RequestHistoryService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.HashMap;

@RestController
@RequestMapping("/booking-room")
public class BookingRoomApi {
    private final BookingRoomService bookingRoomService;

    public BookingRoomApi(BookingRoomService service) {
        this.bookingRoomService = service;
    }

    @PostMapping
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
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(bookingRoomService.detail(companyId, userId, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) throws Exception {
        return ResponseUtils.handlerSuccess(bookingRoomService.delete(id, userId, companyId));
    }

    @PostMapping("/{id}/request")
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
    public ResponseEntity getLastByPackage(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("code") String code) {
        return ResponseUtils.handlerSuccess(bookingRoomService.getLastByPackage(companyId, userId, code));
    }
    @GetMapping("/get-calandar-in-day")
    public ResponseEntity getCalendarInDay(@RequestHeader("cid") Long companyId,
                                           @RequestHeader("uid") String userId,
                                           @RequestParam(required = false) String inDate,
                                           @RequestParam(required = true) String roomCode) {
        return ResponseUtils.handlerSuccess(bookingRoomService.getCalendarInDay(companyId, userId, roomCode, inDate));
    }
}

