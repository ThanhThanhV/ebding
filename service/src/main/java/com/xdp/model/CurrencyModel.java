package com.xdp.model;

import com.xdp.lib.annotation.IdSnowflake;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "unit_type", schema = "md_service")
public class CurrencyModel {

    @Id
    @IdSnowflake
    private Long id;

    @Column(name = "name")
    private String name;
}