package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.command.NoticeTemplateCodeCommand;
import com.xdp.utils.StringFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class NoticeConfigItemDto {
    private String id;
    private String noticeConfig; // thuộc cấu hình
    private String funcCode; // mã chức năng : dự toán, .. lấy từ list chức năng: NoticeFuncCodeEnum.getNameList(), not value
    private String templateCode; // mã mẫu mail, notice: {"email": 123, "noty": 456}
    private String times; // các lần lặp: ;21;22;3;

    public List<String> getTimes() {
        try {
            if (this.times == null) {
                return null;
            }
            return StringFormat.parsToList(this.times, ";");
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<NoticeTemplateDto> getTemplateCode() {
        try {
            if (this.templateCode == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.templateCode, NoticeTemplateDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
