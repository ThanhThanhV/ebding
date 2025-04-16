package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingEvaluationItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingEvaluationItemRepository extends BaseRepo<BiddingEvaluationItem, Long> {
    List<BiddingEvaluationItem> findByCompanyIdAndIdInAndStatus(Long cid, List<Long> ids, Integer status);

    List<BiddingEvaluationItem> findByCompanyIdAndBiddingEvaluationIdAndStatus(Long cid, Long id, Integer status);

    List<BiddingEvaluationItem> findByCompanyIdAndBiddingEvaluationIdInAndStatus(Long cid, List<Long> ids, Integer status);
    List<BiddingEvaluationItem> findByCompanyIdAndBiddingEvaluationIdInAndBiddingPackageItemIdAndStatus(Long cid, List<Long> ids, String itemId, Integer status);

    List<BiddingEvaluationItem> findAllByBiddingEvaluationIdAndStatus(Long id, Integer status);


}
