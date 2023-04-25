package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BookingRoom;
import org.springframework.stereotype.Repository;


@Repository
public interface BookingRoomRepository extends BaseRepo<BookingRoom, String> {

}
