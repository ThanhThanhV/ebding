package com.xdp.ebiddinglib.services;

import com.xdp.lib.dto.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.*;

@Service
@Slf4j
public class NotificationRestFullService {
    @Value("${nspace.service.notice.URL}")
    public String UserServiceURL;
    @Value("${nspace.service.notice.key}")
    public String UserServiceKey;

    protected HttpHeaders createHeader(String userId, Long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("uid", userId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("key", UserServiceKey);
        return headers;
    }

    public void publishNotice(String requestUserId, long companyId, String channel, String content, Set<String> toUserIds) {
        try {
            URI uri = new URI(UserServiceURL + "/publish/notice");
            HttpMethod method = HttpMethod.POST;
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = createHeader(requestUserId, companyId);
            Map<String, Object> cmd = new HashMap<>();
            Map<String, Object> payload = new HashMap<>();
            payload.put("cid", companyId);
            payload.put("content", content);
            cmd.put("channel", channel);
            cmd.put("payload", payload);
            payload.put("to", toUserIds);
            HttpEntity request = new HttpEntity<>(cmd, headers);
            ParameterizedTypeReference<BaseResponse<Object>> responeType = new ParameterizedTypeReference<BaseResponse<Object>>() {
            };
            ResponseEntity response = restTemplate.exchange(uri, method, request, responeType);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
