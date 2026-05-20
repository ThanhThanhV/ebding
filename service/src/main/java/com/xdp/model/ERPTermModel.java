package com.xdp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Instant;

@Data
@Entity
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "erp_term", schema = "md_service")
public class ERPTermModel {

    @Id

        @GeneratedValue
    @UuidGenerator
    private Long id;

    @Column(name = "term")
    private Integer term;

    @Column(name = "term_name")
    private String termName;
}