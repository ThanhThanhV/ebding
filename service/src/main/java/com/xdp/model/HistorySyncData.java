package com.xdp.model;

import com.xdp.lib.annotation.IdSnowflake;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "history_sync_data")
@SQLDelete(sql = "UPDATE {h-schema}history_sync_data SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class HistorySyncData extends ExPersistableEntity<Long>{
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private String error;
    private String data;
    private String topicName;
    private String groupName;
}
