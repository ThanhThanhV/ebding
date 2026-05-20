package com.xdp.command;

import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class NoticeConfigItemCreateOrUpdateCommand implements Serializable {
    private String id;
//    private String noticeConfig; // thuộc cấu hình
    private String funcCode; // mã chức năng : dự toán, .. lấy từ list chức năng: NoticeFuncCodeEnum.getNameList(), not value
    private ValidList<NoticeTemplateCodeCommand> templateCode; // mã mẫu mail, notice: {"email": 123, "noty": 456}
    private ValidList<String> times; // các lần lặp: ;21;22;3;
}
