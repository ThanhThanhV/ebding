package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SupplierEvaluation;

import java.util.List;

public interface SupplierEvaluationRepo extends  BaseRepo<SupplierEvaluation, Long> {

    List<SupplierEvaluation> findBySupplierPreQualificationFormId(Long id);
}