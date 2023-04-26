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
@Table(name = "notice_config_item")
public class NoticeConfigItem extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String application;
    private String noticeConfig; // thuộc cấu hình
    private String funcCode; // mã chức năng : dự toán, .. lấy từ list chức năng: NoticeFuncCodeEnum.getNameList(), not value
    private String templateCode; // mã mẫu mail, notice: {"email": 123, "noty": 456}
    private String times; // các lần lặp: ;21;22;3;
}
