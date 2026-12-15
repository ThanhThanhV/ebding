package com.xdp.config;

import com.xdp.model.ShoppingSectorAware;
import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Giữ lĩnh vực mua sắm đã lưu của dòng hàng ({@link ShoppingSectorAware}) khi lưu qua repository
 * ({@code save}, {@code saveAll}, {@code saveAndFlush}, ...).
 * <p>
 * Lĩnh vực chỉ lấy từ giá trị FE truyền lên (không tra MD). Nhiều luồng cập nhật dựng lại entity từ DTO nên
 * FE không gửi lại lĩnh vực thì dòng đã có trong DB sẽ mất giá trị: aspect gán lại lĩnh vực đang lưu trong DB
 * cho các dòng có id mà lĩnh vực đang trống. Dòng mới FE không truyền ⇒ để trống.
 */
@Slf4j
@Aspect
@Component
public class ShoppingSectorSaveAspect {

    @PersistenceContext
    private EntityManager em;

    @Before("execution(* org.springframework.data.repository.CrudRepository+.save*(..)) && args(arg,..)")
    public void keepSavedSector(Object arg) {
        List<ShoppingSectorAware> missing = new ArrayList<>();
        if (arg instanceof ShoppingSectorAware row) {
            if (row.getShoppingSectorId() == null) {
                missing.add(row);
            }
        } else if (arg instanceof Iterable<?> iterable) {
            for (Object o : iterable) {
                if (o instanceof ShoppingSectorAware row && row.getShoppingSectorId() == null) {
                    missing.add(row);
                }
            }
        }
        if (missing.isEmpty()) {
            return;
        }
        try {
            restoreSaved(missing);
        } catch (Exception e) {
            // Không bao giờ chặn việc lưu chứng từ vì lĩnh vực mua sắm
            log.warn("Không giữ được lĩnh vực mua sắm đã lưu: {}", e.getMessage());
        }
    }

    /** Dòng đã lưu trước đó (có id trong DB) ⇒ gán lại lĩnh vực đang lưu trong DB. */
    private void restoreSaved(List<ShoppingSectorAware> rows) {
        Map<Class<?>, Map<Object, ShoppingSectorAware>> byType = new HashMap<>();
        var unitUtil = em.getEntityManagerFactory().getPersistenceUnitUtil();
        for (ShoppingSectorAware r : rows) {
            Object id = unitUtil.getIdentifier(r);
            if (id != null) {
                byType.computeIfAbsent(Hibernate.getClass(r), k -> new HashMap<>()).put(id, r);
            }
        }
        byType.forEach((type, byId) -> {
            String entityName = em.getMetamodel().entity(type).getName();
            List<Object> ids = new ArrayList<>(byId.keySet());
            for (int i = 0; i < ids.size(); i += 1000) {
                List<Object[]> saved = em.createQuery("select e.id, e.shoppingSectorId from " + entityName
                                + " e where e.id in :ids and e.shoppingSectorId is not null", Object[].class)
                        .setParameter("ids", ids.subList(i, Math.min(i + 1000, ids.size())))
                        .setFlushMode(FlushModeType.COMMIT) // không flush thay đổi đang chờ chỉ vì câu đọc này
                        .getResultList();
                for (Object[] s : saved) {
                    ShoppingSectorAware row = byId.get(s[0]);
                    if (row != null && Objects.isNull(row.getShoppingSectorId())) {
                        row.setShoppingSectorId((Long) s[1]);
                    }
                }
            }
        });
    }
}
