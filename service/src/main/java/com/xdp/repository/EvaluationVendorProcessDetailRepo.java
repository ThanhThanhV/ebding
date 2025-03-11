package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationVendorProcessDetail;

import java.util.List;

public interface EvaluationVendorProcessDetailRepo extends BaseRepo<EvaluationVendorProcessDetail, Long> {

    List<EvaluationVendorProcessDetail> findAllByEvaluationVendorProcessId(Long id);
}
