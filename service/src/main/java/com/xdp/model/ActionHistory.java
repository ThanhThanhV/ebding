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
@Table(name = "action_history")
public class ActionHistory extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String application;
//    private String biddingPackageCode; // mã gói thầuss
    // origin
    private String refType; // Document
    private String refId; // DocumentId
    //destination
    private String contentType; // Vendor
    private String contentId; // vendorCode
    private String source; // Nguồn ADMIN or PORTAL
    private String type; // DOWNLOAD, VIEW
    private Integer count; // số lần
}
