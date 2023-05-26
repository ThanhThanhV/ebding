package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackagePart;
import org.springframework.stereotype.Repository;

@Repository
public interface BpPartRepository extends BaseRepo<BiddingPackagePart, String> {
}
