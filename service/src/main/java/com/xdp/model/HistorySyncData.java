package com.xdp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "history_sync_data", indexes = @Index(name = "fn_index", columnList = "refType, refId"))
@SQLDelete(sql = "UPDATE {h-schema}history_sync_data SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class HistorySyncData extends ExPersistableEntity<Long>{
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String error;
    private String data;
    private String topic;
    private String group;

}
