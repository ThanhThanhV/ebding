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

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "object_assign")
@SQLDelete(sql = "UPDATE {h-schema}object_assign  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class ObjectAssign extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String application;
    private String type; // ASSIGN, SWITCH, TASK --> default: task
    private String refType; // BiddingPackage
    private String refId; // 40
    private String userId; // user member
    private String userName; // user member
    private String state = "Pending"; // null, Pending, In_Progress, Completed, Older, New --> ObjectAssignStateEnum
}
