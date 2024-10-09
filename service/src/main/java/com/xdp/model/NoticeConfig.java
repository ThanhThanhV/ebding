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
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "notice_config")
@SQLDelete(sql = "UPDATE {h-schema}notice_config  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class NoticeConfig extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String application;
    private String refType; // mặc định cấu hình cho gói thầu BiddingPackage
    private String condition; // loại hình thức lựa chọn nhà thầu
    private String code; // Mã cấu hình
    private String state; // trạng thái: CommonStateEnum: YES - active/ NO - disable
}
