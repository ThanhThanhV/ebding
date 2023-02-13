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
@Table(
    name = "bidding_package_vendor",
    uniqueConstraints={
        @UniqueConstraint(columnNames = {"biddingPackageCode", "vendorCode", "email"})
    }
)
public class BiddingPackageVendor extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingPackageCode;
    private String vendorCode;
    @Column(columnDefinition = "nvarchar(255)", length = 255)
    private String vendorName;
    private String taxIdentificationNumber;
    @Column(columnDefinition = "nvarchar(255)", length = 255)
    private String viceGerent; // người đại diện
    private String email;
    private String phoneNumber;
    private String state; //CONFIRMED, REJECTED, PENDING, DRAFT - default
}
