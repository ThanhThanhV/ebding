//package com.xdp.repository;
//
//import com.xdp.lib.models.BaseEntity;
//import com.xdp.lib.repo.BaseRepo;
//import org.springframework.data.jdbc.repository.query.Modifying;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.NoRepositoryBean;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.io.Serializable;
//import java.util.List;
//
//@NoRepositoryBean
//public interface CommonRepository<E extends BaseEntity, ID extends Serializable> extends BaseRepo<E, ID> {
//    @Override
//    @Transactional(readOnly = true)
//    @Query("select e from #{#entityName} e where e.status <> 0")
//    List<E> findAll();
//
//    /*@Override
//    @Transactional(readOnly = true)
//    @Query("select e from #{#entityName} e where e.id in ?1 and e.status <> 0")
//    Iterable<E> findAll(Iterable<ID> ids);
//
//    @Override
//    @Transactional(readOnly = true)
//    @Query("select e from #{#entityName} e where e.id = ?1 and e.status <> 0")
//    E findOne(ID id);*/
//
//    //Look up deleted entities
//    @Query("select e from #{#entityName} e where e.status = 0")
//    @Transactional(readOnly = true)
//    List<E> findInactive();
//
//    @Override
//    @Transactional(readOnly = true)
//    @Query("select count(e) from #{#entityName} e where e.status <> 0")
//    long count();
//
//    /*@Override
//    @Transactional(readOnly = true)
//    default boolean exists(ID id) {
//        return findOne(id) != null;
//    }*/
//
//    /*@Override
//    @Query("update #{#entityName} e set e.status=0 where e.id = ?1")
//    @Transactional
//    @Modifying
//    void delete(ID id);*/
//
//
//    /*@Override
//    @Transactional
//    default void delete(E entity) {
//        delete((ID) entity.getId());
//    }*/
//
//    /*@Override
//    @Transactional
//    default void delete(Iterable<? extends E> entities) {
//        entities.forEach(entitiy -> delete((ID) entitiy.getId()));
//    }*/
//
//    @Override
//    @Query("update #{#entityName} e set e.status=0")
//    @Transactional
//    @Modifying
//    void deleteAll();
//}