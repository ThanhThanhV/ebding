package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.BookingRoomCreateOrUpdateCommand;
import com.xdp.dto.BookingRoomDto;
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

    private void requestToEO(Long companyId) {
//        eofficeService.postRequestBookingRoom(companyId, null);
    }

    @Transactional
    public BookingRoomDto create(Long companyId, String actorId, BookingRoomCreateOrUpdateCommand command){
        BookingRoom bookingRoom = MapperUtils.map(command, BookingRoom.class);

        if (command.getMeetingVisitorEmails() != null) {
            bookingRoom.setMeetingVisitorEmails(StringFormat.convertToString(command.getMeetingVisitorEmails(), ";"));
            bookingRoom.setState(BookingRoomStateEnum.DRAFT.getValue());
        }

        bookingRoom = repository.save(bookingRoom);

        // send the request to eoffice
//        requestToEO(companyId);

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

    @Transactional
    public BookingRoomDto detail(Long companyId, String actorId, String id) {
        BookingRoom bookingRoom = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

        return MapperUtils.map(bookingRoom, BookingRoomDto.class);
    }

//    @Transactional
//    public BiddingReport changeState(Long companyId, String actorId, String id, String state) {
//        BiddingReport biddingReport = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));
//        //@@@FIXME: check state
//        biddingReport.setState(state);
//        return repository.save(biddingReport);
//    }

}
