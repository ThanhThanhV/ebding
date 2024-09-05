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

import jakarta.persistence.*;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "vendor_shorlist")
@SQLDelete(sql = "UPDATE {h-schema}vendor_shorlist  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class VendorShortlist extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingPackageCode;
    private String code;
    @Column(columnDefinition = "varchar(1000)")
    private String name;
    private String email;
    private String phoneNumber;
    @Column(columnDefinition = "varchar(1000)")
    private String representative;
}
