package com.xdp.repository;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.ResolvableType;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.parser.PartTree;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bắt lỗi khởi động "No property 'xxx' found for type ..." của Spring Data mà unit test mock repository không thấy:
 * method không có @Query thì tên phải dịch được thành truy vấn (PartTree) theo entity.
 * Ví dụ đã gặp 24/11/2026: chèn method mới giữa @Query và findMaxVersion → findMaxVersion mất @Query → app không lên.
 */
class RepositoryDerivedQueryTest {

    @Test
    void moiMethodKhongCoQueryPhaiDichDuocThanhTruyVan() throws Exception {
        var scanner = new ClassPathScanningCandidateComponentProvider(false) {
            @Override
            protected boolean isCandidateComponent(org.springframework.beans.factory.annotation.AnnotatedBeanDefinition bd) {
                return bd.getMetadata().isInterface();
            }
        };
        scanner.addIncludeFilter(new AssignableTypeFilter(Repository.class));

        // Khai báo lại method CRUD/Specification có sẵn (findAll, findById, save...) do Spring Data tự cài, không qua PartTree
        java.util.Set<String> baseMethods = new java.util.HashSet<>();
        for (Class<?> base : List.of(org.springframework.data.jpa.repository.JpaRepository.class,
                org.springframework.data.jpa.repository.JpaSpecificationExecutor.class,
                org.springframework.data.repository.query.QueryByExampleExecutor.class)) {
            for (Method bm : base.getMethods()) baseMethods.add(bm.getName());
        }

        List<String> errors = new ArrayList<>();
        for (var bd : scanner.findCandidateComponents("com.xdp.repository")) {
            Class<?> repo = Class.forName(bd.getBeanClassName());
            Class<?> domain = ResolvableType.forClass(repo).as(Repository.class).getGeneric(0).resolve();
            if (domain == null) continue;
            for (Method m : repo.getDeclaredMethods()) {
                if (m.isDefault() || Modifier.isStatic(m.getModifiers()) || m.isSynthetic()) continue;
                if (m.isAnnotationPresent(Query.class) || m.isAnnotationPresent(Modifying.class)) continue;
                if (baseMethods.contains(m.getName())) continue;
                try {
                    new PartTree(m.getName(), domain);
                } catch (Exception e) {
                    errors.add(repo.getSimpleName() + "." + m.getName() + ": " + e.getMessage());
                }
            }
        }
        assertThat(errors).as("Method repository không dịch được thành truy vấn").isEmpty();
    }
}
