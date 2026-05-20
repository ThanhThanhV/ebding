package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;
import java.time.Instant;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "document")
@SQLDelete(sql = "UPDATE {h-schema}document SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class Document extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    private String application;
    private String biddingPackageCode; // mã gói thầu
    private String refType;
    private String refId;
    private Long documentId; // id của văn bản trong QLVB
    // ref to constant
    private String contentType;
    @Column(columnDefinition = "varchar(4000)")
    private String contentId;
    @Column(columnDefinition = "varchar(255)")
    private String name;
    private String state; // null, normal, signing, signed, reject, reference
    @Column(columnDefinition = "varchar(1000)", length = 1000)
    private String ref; // tham chiếu tới id của văn bản gốc (Tùng note: id từ eO trả về)
    private String approvalFileId; // tham chiếu tới id của file sau download từ eo (có thể có hoặc k do có download bất đồng bộ)
    private String session; // session ký eoffice
    private String type; // loại văn bản tờ trình, quyết định, báo cáo, ...
    @Column(columnDefinition = "text")
    private String payload; // ngày ký, số văn thư
    private String notes;
    private String code; // mã văn thư tương dương symbol
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant approvedDate; // Ngày ban hành
    private String secret; // Mật khẩu
    private String authorLevel; // Cấp thẩm quyền
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant decodeSecretDate; // ngày giải mã mật khẩu
//    private Integer downCount; // số lần tải file
    private String signSource; // null (eoffice) or agreement
    private String agreeState; // trạng thái ký nhà thầu
    private String createdMasterData; // TRUE / FALSE
    private String submitPerson; // người submit: nếu do admin thì "system", nếu do vendor submit --> mã vendorCode
    private String movedToServer; // SUCCESS, FAILED, NULL - OR - YET --> DocumentMovedStatusEnum
    private Integer isPublic; // default null - 0 - unpublic
    private String locale; // language = vi | en
    private String length; // đếm số lần
//    private String reason; // đếm số lần
    @Column(columnDefinition = "varchar(255)")
    private String titleName; // tên khác của file

    public Boolean getHasSecret() {
        if (secret != null) return Boolean.TRUE;
        else return Boolean.FALSE;
    }

    public String getSecretDisplay() {
        if (decodeSecretDate != null) return secret;
        else return "";
    }

    public String getFileId() {
        return approvalFileId != null? approvalFileId : notes;
    }

    public String getTitleName() {
        return titleName != null? titleName : name;
    }
}
