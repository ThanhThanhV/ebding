package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "email_template")
public class EmailTemplate extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String templateCode;
    @Column(columnDefinition = "nvarchar(500)")
    private String title;
    private String noticeConfigId;
    private String typeMail; // auto or manual
    private String channel; // kênh
    private String locale; // ngôn ngữ
    @Column(columnDefinition = "nvarchar(500)")
    private String emailGroup;
    private String cc;
    private String impact;
}
