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
import jakarta.validation.constraints.NotNull;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "vendor_user")
@SQLDelete(sql = "UPDATE {h-schema}vendor_user  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class VendorUser extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    @Column(unique=true, length = 100)
    private String email;
    @Column(length = 20)
    private String phoneNumber;
    @NotNull
    private String vendorCode;
    private String uid;
    @Column(columnDefinition = "varchar(1000)")
    private String name;
}
