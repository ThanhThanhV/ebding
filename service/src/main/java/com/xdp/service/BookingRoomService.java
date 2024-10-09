package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.dto.BookingRoomResponseDto;
import com.xdp.command.BookingRoomCreateOrUpdateCommand;
import com.xdp.dto.BookingRoomDto;
import com.xdp.dto.BookingRoomEOfficeDto;
import com.xdp.dto.BookingRoomEOfficeRequestDto;
import com.xdp.extern.EofficeService;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BookingRoom;
import com.xdp.repository.BookingRoomRepository;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.BookingRoomStateEnum;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Array;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class BookingRoomService extends BaseService<BookingRoom, String, BookingRoomRepository>  {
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
        }

        if (command.getMembers() != null) {
            bookingRoom.setMembers(StringFormat.convertToString(command.getMembers(), ";"));
        }

        BookingRoomEOfficeRequestDto bookingRoomEOfficeRequestDto = BookingRoomEOfficeRequestDto.builder()
                .action("create-booking")
                .payload(MapperUtils.map(bookingRoom, BookingRoomEOfficeDto.class)).build();

//        BookingRoomResponseDto res = eofficeService.postRequestBookingRoom(companyId, bookingRoomEOfficeRequestDto);
        BookingRoomResponseDto res = new BookingRoomResponseDto();
        if (res.getStatusCode() == 1) {
            bookingRoom.setSessionCode((String) res.getData());
            bookingRoom.setState(BookingRoomStateEnum.BOOKED.getValue());
            bookingRoom = repository.save(bookingRoom);

            return MapperUtils.map(bookingRoom, BookingRoomDto.class);
        }
        else {
            Log.error(res.getMessage());
            throw new BusinessException(BusinessCode.request_error);
        }
    }

    @Transactional
    public BookingRoomDto update(Long companyId, String actorId, String id, BookingRoomCreateOrUpdateCommand command) {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        BeanUtils.copyProperties(command, bookingRoom, "id", "biddingPackageCode", "userName", "meetingVisitorEmails");

        if (command.getMeetingVisitorEmails() != null) {
            bookingRoom.setMeetingVisitorEmails(StringFormat.convertToString(command.getMeetingVisitorEmails(), ";"));
        }
        if (command.getMembers() != null) {
            bookingRoom.setMembers(StringFormat.convertToString(command.getMembers(), ";"));
        }

        bookingRoom = repository.save(bookingRoom);

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    //@Transactional(readOnly = true)
    public BookingRoomDto detail(Long companyId, String actorId, String id) {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    //@Transactional(readOnly = true)
    public BookingRoomDto requestToEOffice(Long companyId, String actorId, String id) {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        // send the request to eoffice
        BookingRoomEOfficeRequestDto bookingRoomEOfficeRequestDto = BookingRoomEOfficeRequestDto.builder()
                .action("create-booking")
                .payload(MapperUtils.map(bookingRoom, BookingRoomEOfficeDto.class)).build();

//        BookingRoomResponseDto res = eofficeService.postRequestBookingRoom(companyId, bookingRoomEOfficeRequestDto);
        BookingRoomResponseDto res = new BookingRoomResponseDto();
        if (res.getStatusCode() == 1) {

        }
        else {

        }

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    @Transactional
    public BookingRoomDto getLastByPackage(Long companyId, String uid, String biddingPackageCode) {
        BookingRoom bookingRoom = repository.findTopByCompanyIdAndBiddingPackageCodeAndStateInOrderByCreateDateDesc(companyId,
                biddingPackageCode, List.of(BookingRoomStateEnum.BOOKED.getValue())).orElse(null);
        if (bookingRoom == null) return null;
        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    @Transactional
    public BookingRoomDto cancel(Long companyId, String requester, String id, HashMap<String,String> cmd) throws Exception {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        // cancel booking
        BookingRoomEOfficeDto bookingRoomEOfficeDto = MapperUtils.map(bookingRoom, BookingRoomEOfficeDto.class);

        String sessionCode = bookingRoom.getSessionCode();
        String userName = bookingRoomEOfficeDto.getUserName();
        HashMap<String, String> payload = new HashMap<>() {{
            put("serialNumber", sessionCode);
            put("userName", userName);
            put("comment", cmd.get("reason"));
        }};
        BookingRoomEOfficeRequestDto bookingRoomEOfficeRequestDto = BookingRoomEOfficeRequestDto.builder()
                .action("cancel-booking")
                .payload(payload).build();

//        BookingRoomResponseDto res = eofficeService.postRequestBookingRoom(companyId, bookingRoomEOfficeRequestDto);
        BookingRoomResponseDto res = new BookingRoomResponseDto();
        if (res.getStatusCode() == 1) {
            bookingRoom.setState(BookingRoomStateEnum.CANCELED.getValue());
            bookingRoom.setReason(cmd.get("reason"));
            bookingRoom = repository.save(bookingRoom);

            return MapperUtils.map(bookingRoom, BookingRoomDto.class);

        } else {
            Log.error(res.getMessage());
            throw new BusinessException(BusinessCode.request_error);
        }
    }

    @Transactional
    public Object getCalendarInDay(Long companyId, String uid, String roomCode, String inDay) {
        try {
//            Date start = new SimpleDateFormat("yyyy-MM-dd").parse(inDay);
            Date inDayValue = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse(inDay);
            String tmp = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(inDayValue);
            HashMap<String, String> payload = new HashMap<>() {{
                put("filterDate", tmp);
                put("mettingRoomCode", roomCode);
            }};
            BookingRoomEOfficeRequestDto bookingRoomEOfficeRequestDto = BookingRoomEOfficeRequestDto.builder()
                    .action("current-booking")
                    .payload(payload).build();

//            BookingRoomResponseDto res = eofficeService.postRequestBookingRoom(companyId, bookingRoomEOfficeRequestDto);
            BookingRoomResponseDto res = new BookingRoomResponseDto();
            if (res.getStatusCode() == 1) return res.getData();
            else return res;

        } catch (Exception ex) {
            return null;
        }
    }
}
