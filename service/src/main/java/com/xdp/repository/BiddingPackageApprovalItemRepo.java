package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageApprovalItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingPackageApprovalItemRepo extends BaseRepo<BiddingPackageApprovalItem, Long> {
    List<BiddingPackageApprovalItem> findByBiddingPackageApprovalId(Long id);
}
