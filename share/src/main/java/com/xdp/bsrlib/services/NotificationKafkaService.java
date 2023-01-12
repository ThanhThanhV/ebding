package com.xdp.bsrlib.services;

import com.xdp.kafka.dto.EventRequest;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.DateUtil;
import com.xdp.lib.utils.MessageContext;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@Transactional
public class NotificationKafkaService {
    private final EventFactory eventFactory;

    public NotificationKafkaService(EventFactory _eventFactory) {
        eventFactory = _eventFactory;
    }

//    private NoticeTemplateDTO getTemplate(String userId, long companyId, String type, String action, String channel) {
//        NoticeTemplateDTO templateDTO = null;
//        try {
//            templateDTO = _taskController.getNoticeTemplate(userId, companyId, type, channel, action);
//        } catch (Exception e) {
//        }
//
//        return templateDTO;
//    }

    private List<String> getToUserIds(String actionUserId, List<String> toUserIds, List<String> userIds) {
        if (toUserIds == null) {
            toUserIds = new ArrayList<>();
        }

        if (userIds != null) {
            for (String userId : userIds) {
                if (!CompareUtil.compare(actionUserId, userId) && !toUserIds.contains(userId) && !StringUtils.isEmpty(userId)) {
                    toUserIds.add(userId);
                }
            }
        }

        return toUserIds;
    }

    private Locale getTemplateLocale(String strLocale) {
        Locale locale = null;
        if (strLocale != null) {
            String[] arrString = null;
            if (strLocale.contains("_")) {
                arrString = strLocale.split("_");
            } else if (strLocale.contains("-")) {
                arrString = strLocale.split("-");
            }
            if (arrString != null && arrString.length == 2) {
                locale = new Locale(arrString[0], arrString[1]);
            }
        }

        if (locale == null) {
            locale = new Locale("vi", "VN");
        }

        return locale;
    }

    public void sendNotice(long companyId, String userId, String action, String templateType) throws Exception {
//        eventFactory.publishNotice(new EventRequest(event.getChannel(), Long.valueOf(companyId), event, null));
    }

//    public String getCustomField(String code, Locale locale) {
//        code = MessageContext.getMessage("issue.field." + code, locale);
//        code = "${" + code + "}";
//        return code;
//    }

}
