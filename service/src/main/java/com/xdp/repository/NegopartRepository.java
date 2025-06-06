package com.xdp.repository;

import com.xdp.model.NegoPart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NegopartRepository extends JpaRepository<NegoPart, Long>{

}