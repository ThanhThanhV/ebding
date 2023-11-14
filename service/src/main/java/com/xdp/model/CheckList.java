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

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "check_list")
@SQLDelete(sql = "UPDATE {h-schema}check_list SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class CheckList extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String application;
    private String biddingPackageCode; // mã gói thầu
    private String type; // CheckListTypeEnum
    private String refType; // Document
    private String refId; // DocumentIda
    @Column(columnDefinition = "nvarchar(MAX)")
    private String payload; // data json
    private String requireDone; // ALL, ANY
    private String masterUid;
    @Column(columnDefinition = "nvarchar(1000)")
    private String title;
    @Column(columnDefinition = "nvarchar(4000)")
    private String content;
    private String state = "Pending"; // Pending, In_Progress, Completed --> CheckListStateEnum
    private String priority;
}
