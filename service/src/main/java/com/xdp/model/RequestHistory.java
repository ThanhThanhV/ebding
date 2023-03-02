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
@Table(name = "request_history")
public class RequestHistory extends PersistableEntity<String> {
    @Id
    private String id;
    private String application;
    private String requester;
    private String responder;
    private String refType;
    private String refId;
    private String state;
    private String type; // SEND_EOFFICE
    @Column(columnDefinition = "nvarchar(4000)", length = 4000)
    private String requestContent;
    @Column(columnDefinition = "nvarchar(4000)", length = 4000)
    private String responseContent;
}
