package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BookingRoom;
import com.xdp.model.NoticeConfig;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface NoticeConfigRepository extends BaseRepo<NoticeConfig, String> {

}
