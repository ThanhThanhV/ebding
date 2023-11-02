package com.xdp.repository;

import com.xdp.lib.models.BaseEntity;
import com.xdp.lib.repo.BaseRepo;

import java.io.Serializable;
import java.util.List;

public interface BpBaseRepo<E extends BaseEntity, ID extends Serializable> extends BaseRepo<E, ID> {
    @Override
    <S extends E> List<S> saveAll(Iterable<S> entities);

    @Override
    <S extends E> S save(S entity);
}
