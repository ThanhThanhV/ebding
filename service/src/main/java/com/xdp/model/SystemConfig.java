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
@Table(name = "system_config")
@SQLDelete(sql = "UPDATE {h-schema}system_config  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class SystemConfig extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String type;
    private String application;
    private String language;
    @Column(columnDefinition = "nvarchar(4000)")
    private String title;
    @Column(columnDefinition = "nvarchar(MAX)")
    private String content;
}
