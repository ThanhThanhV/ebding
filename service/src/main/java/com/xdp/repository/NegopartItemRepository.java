package com.xdp.repository;

import com.xdp.model.NegoPartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface NegopartItemRepository extends JpaRepository<NegoPartItem, Long> {

}