package com.xdp.config;

import com.xdp.lib.models.BaseEntity;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.event.service.spi.EventListenerRegistry;
import org.hibernate.event.spi.EventType;
import org.hibernate.event.spi.PostInsertEvent;
import org.hibernate.event.spi.PostInsertEventListener;
import org.hibernate.persister.entity.EntityPersister;
import org.springframework.context.annotation.Configuration;

/**
 * {@link BaseEntity#isNew()} (ns-lib) chỉ chuyển false ở {@code @PostLoad}, không có {@code @PostPersist}.
 * Entity vừa insert vẫn isNew = true → lần {@code repository.save(entity)} tiếp theo (ngoài transaction cũ)
 * Spring Data gọi {@code persist} trên entity đã detached → "Detached entity passed to persist".
 *
 * <p>Đăng ký listener POST_INSERT dùng chung: sau khi insert thì {@code markNotNew()} để các lần save sau
 * đi nhánh {@code merge} như entity nạp từ DB.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class MarkNotNewAfterInsertConfig {

    private final EntityManagerFactory entityManagerFactory;

    @PostConstruct
    public void register() {
        SessionFactoryImplementor sessionFactory = entityManagerFactory.unwrap(SessionFactoryImplementor.class);
        EventListenerRegistry registry = sessionFactory.getServiceRegistry().getService(EventListenerRegistry.class);
        registry.appendListeners(EventType.POST_INSERT, new MarkNotNewListener());
        log.info("Registered POST_INSERT listener: BaseEntity.markNotNew()");
    }

    static class MarkNotNewListener implements PostInsertEventListener {
        @Override
        public void onPostInsert(PostInsertEvent event) {
            if (event.getEntity() instanceof BaseEntity<?> entity) {
                entity.markNotNew();
            }
        }

        @Override
        public boolean requiresPostCommitHandling(EntityPersister persister) {
            return false;
        }
    }
}
