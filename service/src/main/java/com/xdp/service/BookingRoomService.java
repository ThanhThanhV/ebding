package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.BookingRoomCreateOrUpdateCommand;
import com.xdp.dto.BookingRoomDto;
import com.xdp.dto.BookingRoomEOfficeDto;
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

        bookingRoom = repository.save(bookingRoom);

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    @Transactional
    public BookingRoomDto update(Long companyId, String actorId, String id, BookingRoomCreateOrUpdateCommand command) {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

        BeanUtils.copyProperties(command, bookingRoom, "id", "biddingPackageCode", "userName", "meetingVisitorEmails");

        if (command.getMeetingVisitorEmails() != null) {
            bookingRoom.setMeetingVisitorEmails(StringFormat.convertToString(command.getMeetingVisitorEmails(), ";"));
        }

        bookingRoom = repository.save(bookingRoom);

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    @Transactional(readOnly = true)
    public BookingRoomDto detail(Long companyId, String actorId, String id) {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    @Transactional(readOnly = true)
    public BookingRoomDto requestToEOffice(Long companyId, String actorId, String id) {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

        // send the request to eoffice
        BookingRoomEOfficeDto bookingRoomEOfficeDto = MapperUtils.map(bookingRoom, BookingRoomEOfficeDto.class);

        Object res = eofficeService.postRequestBookingRoom(companyId, bookingRoomEOfficeDto);

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

    @Transactional
    public BookingRoomDto getLastByPackage(Long companyId, String uid, String biddingPackageCode) {
        BookingRoom bookingRoom = repository.findTopByCompanyIdAndBiddingPackageCodeOrderByCreateDateDesc(companyId,
                biddingPackageCode).orElseThrow(() -> new BsrException(400, "not-found"));

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }
}
