package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageItem;
import org.springframework.stereotype.Repository;

@Repository
public interface BiddingPackageItemRepository extends BaseRepo<BiddingPackageItem, String> {
}
