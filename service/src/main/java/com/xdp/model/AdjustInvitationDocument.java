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
@Table(name = "adjust_invitation_document")
public class AdjustInvitationDocument extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String application;

    @Column(columnDefinition = "nvarchar(500)")
    private String title;

    @Column(columnDefinition = "nvarchar(255)")
    private String biddingPackageCode;

    @Column(columnDefinition = "nvarchar(500)")
    private String biddingPackageName;

    private String vendorSelectionMethod; // phương thức lựa chọn: 1 túi, 2 túi
    private String biddingType; // hình thức

    @Column(columnDefinition = "nvarchar(4000)", length = 4000)
    private String letters; // danh sách công văn

    @Column(columnDefinition = "nvarchar(500)")
    private String additionalBaseOn; // căn cứ bổ sung

    private String state;
}
