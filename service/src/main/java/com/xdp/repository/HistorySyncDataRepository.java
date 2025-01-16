package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.HistorySyncData;
import org.springframework.stereotype.Repository;

@Repository
public interface HistorySyncDataRepository extends BaseRepo<HistorySyncData, Long> {

}
