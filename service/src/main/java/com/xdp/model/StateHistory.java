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

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "state_history")
@SQLDelete(sql = "UPDATE {h-schema}state_history  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class StateHistory extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String application;
    private String refType; // EntityClass
    private String refId; // EntityId
    private String type; // CHANGE_STATE
    private String state; // State
    private String executedPerson; // Id của user thực hiện
    private Date executedAt; // thời gian thực hiện
    @Column(columnDefinition = "nvarchar(1001)")
    private String content; // thời gian thực hiện
    @Column(columnDefinition = "nvarchar(200)")
    private String evaluationName;
}
