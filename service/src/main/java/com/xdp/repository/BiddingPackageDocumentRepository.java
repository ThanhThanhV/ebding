package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface BiddingPackageDocumentRepository extends BaseRepo<BiddingPackageDocument, String> {
    Page<BiddingPackageDocument> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode, Pageable pageable);
}
