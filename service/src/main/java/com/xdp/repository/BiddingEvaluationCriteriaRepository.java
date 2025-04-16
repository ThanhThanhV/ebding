package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingEvaluationCriteria;
import com.xdp.model.BiddingEvaluationCriteria;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingEvaluationCriteriaRepository extends BaseRepo<BiddingEvaluationCriteria, Long> {
    List<BiddingEvaluationCriteria> findByCompanyIdAndIdInAndStatus(Long cid, List<Long> ids, Integer status);
    List<BiddingEvaluationCriteria> findByCompanyIdAndBiddingEvaluationIdAndRefTypeIdAndStatus(Long cid, Long id, String refTypeId, Integer status);

    List<BiddingEvaluationCriteria> findByCompanyIdAndBiddingEvaluationIdAndStatus(Long cid, Long id, Integer status);

    List<BiddingEvaluationCriteria> findByCompanyIdAndBiddingEvaluationIdInAndStatus(Long cid, List<Long> ids, Integer status);

    List<BiddingEvaluationCriteria> findAllByBiddingEvaluationIdAndStatus(Long id, Integer status);

    List<BiddingEvaluationCriteria> findByCompanyIdAndBiddingEvaluationIdInAndRefTypeIdAndStatus(Long cid, List<Long> ids, String refTypeId, Integer status);


}
