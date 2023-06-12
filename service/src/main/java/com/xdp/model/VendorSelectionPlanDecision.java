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
@Table(name = "vendor_selection_plan_decision")
public class VendorSelectionPlanDecision extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String number;
    private String effectDate;
    private String releaseDate;
    @Column(columnDefinition = "nvarchar(4000)")
    private String description;
    private String releaseOffice;
    private String vendorSelectionPlanId;
    @Column(columnDefinition = "nvarchar(500)")
    private String decision;
    private String type;
}
