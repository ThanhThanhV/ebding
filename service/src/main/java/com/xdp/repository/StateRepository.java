package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.State;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StateRepository extends BaseRepo<State, String> {

    Optional<State> findByRefIdAndRefType(String refId, String refType);
}
