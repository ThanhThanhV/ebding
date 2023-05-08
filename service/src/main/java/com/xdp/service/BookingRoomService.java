package com.xdp.service;

import com.xdp.ebidding.exception.EBiddingException;
import com.xdp.command.BookingRoomCreateOrUpdateCommand;
import com.xdp.dto.BookingRoomDto;
import com.xdp.dto.BookingRoomEOfficeDto;
import com.xdp.dto.BookingRoomEOfficeRequestDto;
import com.xdp.extern.EofficeService;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BookingRoom;
import com.xdp.repository.BookingRoomRepository;
import com.xdp.utils.StringFormat;
import com.xdp.utils.enums.BookingRoomStateEnum;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;

@Service
public class BookingRoomService extends BaseService<BookingRoom, String, BookingRoomRepository> implements Loggable {
    private final EofficeService eofficeService;

    public BookingRoomService(BookingRoomRepository bookingRoomRepository, PushToSap push, EofficeService eofficeService) {
        super(bookingRoomRepository);
        this.eofficeService = eofficeService;
    }

    @Transactional
    public BookingRoomDto create(Long companyId, String actorId, BookingRoomCreateOrUpdateCommand command){
        BookingRoom bookingRoom = MapperUtils.map(command, BookingRoom.class);
        bookingRoom.setCompanyId(companyId);
        if (command.getMeetingVisitorEmails() != null) {
            bookingRoom.setMeetingVisitorEmails(StringFormat.convertToString(command.getMeetingVisitorEmails(), ";"));
            bookingRoom.setState(BookingRoomStateEnum.DRAFT.getValue());
        }

        BookingRoomEOfficeRequestDto bookingRoomEOfficeRequestDto = BookingRoomEOfficeRequestDto.builder()
                .action("create-booking")
                .payload(MapperUtils.map(bookingRoom, BookingRoomEOfficeDto.class)).build();

        Object res = eofficeService.postRequestBookingRoom(companyId, bookingRoomEOfficeRequestDto);

        bookingRoom = repository.save(bookingRoom);

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    @Transactional
    public BookingRoomDto update(Long companyId, String actorId, String id, BookingRoomCreateOrUpdateCommand command) {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new EBiddingException(400, "not-found"));

        BeanUtils.copyProperties(command, bookingRoom, "id", "biddingPackageCode", "userName", "meetingVisitorEmails");

        if (command.getMeetingVisitorEmails() != null) {
            bookingRoom.setMeetingVisitorEmails(StringFormat.convertToString(command.getMeetingVisitorEmails(), ";"));
        }

        bookingRoom = repository.save(bookingRoom);

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    @Transactional(readOnly = true)
    public BookingRoomDto detail(Long companyId, String actorId, String id) {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new EBiddingException(400, "not-found"));

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    @Transactional(readOnly = true)
    public BookingRoomDto requestToEOffice(Long companyId, String actorId, String id) {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new EBiddingException(400, "not-found"));

        // send the request to eoffice
        BookingRoomEOfficeRequestDto bookingRoomEOfficeRequestDto = BookingRoomEOfficeRequestDto.builder()
                .action("create-booking")
                .payload(MapperUtils.map(bookingRoom, BookingRoomEOfficeDto.class)).build();

        Object res = eofficeService.postRequestBookingRoom(companyId, bookingRoomEOfficeRequestDto);
        // save sessionCode

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    @Transactional
    public BookingRoomDto getLastByPackage(Long companyId, String uid, String biddingPackageCode) {
        BookingRoom bookingRoom = repository.findTopByCompanyIdAndBiddingPackageCodeOrderByCreateDateDesc(companyId,
                biddingPackageCode).orElseThrow(null);

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    @Transactional
    public boolean cancel(Long companyId, String requester, String id, HashMap<String,String> cmd) throws Exception {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new EBiddingException(400, "not-found"));
        // cancel booking
        HashMap<String, String> payload = new HashMap<>() {{
            put("serialNumber", bookingRoom.getSessionCode());
            put("userName", bookingRoom.getUserName());
            put("comment", cmd.get("reason"));
        }};
        BookingRoomEOfficeRequestDto bookingRoomEOfficeRequestDto = BookingRoomEOfficeRequestDto.builder()
                .action("cancel-booking")
                .payload(payload).build();

        Object res = eofficeService.postRequestBookingRoom(companyId, bookingRoomEOfficeRequestDto);
        return true;
    }

    @Transactional
    public BookingRoomDto getCalendarInDay(Long companyId, String uid, String roomCode, Date inDay) {
        HashMap<String, String> payload = new HashMap<>() {{
            put("filterDate", inDay.toString());
            put("mettingRoomCode", roomCode);
        }};
        BookingRoomEOfficeRequestDto bookingRoomEOfficeRequestDto = BookingRoomEOfficeRequestDto.builder()
                .action("current-booking")
                .payload(payload).build();

        Object res = eofficeService.postRequestBookingRoom(companyId, bookingRoomEOfficeRequestDto);

        return null;
    }
}
