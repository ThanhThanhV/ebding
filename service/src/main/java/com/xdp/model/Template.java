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
@Table(name = "template")
@SQLDelete(sql = "UPDATE {h-schema}template  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class Template extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    @Column(columnDefinition = "varchar(255)")
    private String name;
    private String type;// loại gói thầu
    private String form; //hình thức
    private String method; // phương thức
    private String role;
    private String language;
    private String attachmentId;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant startDate;
    //    private Instant endDate;
    private String templateGroupId;
    private String biddingType;
    private String evaluateTechMethod;
    private String evaluateFinanceMethod;
}
