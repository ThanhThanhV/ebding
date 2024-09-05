package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "history", indexes = @Index(name = "fn_index", columnList = "refType, refId"))
@SQLDelete(sql = "UPDATE {h-schema}history SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class History extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String application;
    private String refType;
    private String refId;
    // {key1: val1, key2: val2, ..} json
    @Column(columnDefinition = "varchar", length=2000)
    private String content;
    @NotNull
    private String action;
    private String parentRef; // link tới parent
    @Column(columnDefinition = "varchar")
    private String evaluationName; //ten tieu chi
}
