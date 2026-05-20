package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "system_config")
@SQLDelete(sql = "UPDATE {h-schema}system_config  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class SystemConfig extends PersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    private String type;
    private String application;
    private String language;
    @Column(columnDefinition = "varchar(4000)")
    private String title;
    @Column(columnDefinition = "text")
    private String content;
}
