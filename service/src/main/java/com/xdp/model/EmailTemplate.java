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

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "email_template")
@SQLDelete(sql = "UPDATE {h-schema}email_template SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class EmailTemplate extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String templateCode;
    @Column(columnDefinition = "varchar(500)")
    private String title;
    private String noticeConfigId;
    private String typeMail; // auto or manual
    private String channel; // kênh
    private String locale; // ngôn ngữ
    @Column(columnDefinition = "varchar(500)")
    private String emailGroup;
    private String cc;
    private String impact;
}
