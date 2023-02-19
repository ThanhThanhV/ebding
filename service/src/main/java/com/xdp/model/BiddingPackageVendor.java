package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(
    name = "bidding_package_vendor",
    uniqueConstraints={
        @UniqueConstraint(columnNames = {"biddingPackageCode", "code", "email"})
    }
)
public class BiddingPackageVendor extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingPackageCode;
    private String code;
    @Column(columnDefinition = "nvarchar(255)", length = 255)
    private String formalName;
    private String taxIdentificationNumber;
    @Column(columnDefinition = "nvarchar(255)", length = 255)
    private String representative; // người đại diện
    private String email;
    private String phoneNumber;
    private String state; //CONFIRMED, REJECTED, PENDING, DRAFT - default
    private String userId;

    // for policy deploy
    private String policyDeployId;
//    @Column(columnDefinition = "nvarchar(255)")
//    private String reportNumber;
//    private Date reportDate;
//    @Column(columnDefinition = "nvarchar(255)")
//    private String reason;
}
