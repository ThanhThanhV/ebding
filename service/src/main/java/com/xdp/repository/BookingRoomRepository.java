package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BookingRoom;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface BookingRoomRepository extends BaseRepo<BookingRoom, String> {
    Optional<BookingRoom> findTopByCompanyIdAndBiddingPackageCodeOrderByCreateDateDesc(Long companyId, String biddingPackageCode);

    Optional<BookingRoom> findTopByCompanyIdAndBiddingPackageCodeAndStateInOrderByCreateDateDesc(
            Long companyId, String biddingPackageCode, List<String> states);
}
