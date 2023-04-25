package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SingleContract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface SingleContractRepository extends JpaRepository<SingleContract, String>, BaseRepo<SingleContract, String> {
}