package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationFormV2;

import java.util.Optional;

public interface EvaluationFormV2Repository extends BaseRepo<EvaluationFormV2, String> {
    Optional<EvaluationFormV2> findByCompanyIdAndId(Long cid, String id);
    Optional<EvaluationFormV2> findByCompanyIdAndBiddingDocumentId(Long cid, Long biddingDocumentId);

}
