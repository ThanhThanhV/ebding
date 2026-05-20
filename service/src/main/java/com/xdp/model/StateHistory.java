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
import java.time.Instant;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "state_history")
@SQLDelete(sql = "UPDATE {h-schema}state_history  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class StateHistory extends PersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    private String application;
    private String refType; // EntityClass
    private String refId; // EntityId
    private String type; // CHANGE_STATE
    private String state; // State
    private String executedPerson; // Id của user thực hiện
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant executedAt; // thời gian thực hiện
    @Column(columnDefinition = "varchar(1001)")
    private String content; // thời gian thực hiện
    @Column(columnDefinition = "varchar(2000)")
    private String request;

}
