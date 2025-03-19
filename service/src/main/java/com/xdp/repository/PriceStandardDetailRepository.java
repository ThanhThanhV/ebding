package com.xdp.repository;

import com.xdp.model.PriceStandardDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceStandardDetailRepository extends JpaRepository<PriceStandardDetail, Long> {
    List<PriceStandardDetail> findByPriceStandardId(Long companyId);
}