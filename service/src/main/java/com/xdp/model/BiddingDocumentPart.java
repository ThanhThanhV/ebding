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
@Table(name = "bidding_document_part")
public class BiddingDocumentPart extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private Integer number;
    private String biddingDocumentId;
    @Column(columnDefinition = "nvarchar(255)")
    private String part;
    @Column(columnDefinition = "nvarchar(255)")
    private String processTime;
    private String coverValue;
    @Column(columnDefinition = "nvarchar(500)")
    private String coverUnit;
}
