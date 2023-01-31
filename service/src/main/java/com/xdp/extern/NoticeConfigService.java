package com.xdp.extern;

import com.xdp.bsrlib.services.dto.MailTemplateDto;
import com.xdp.dto.NoticeConfigTemplateDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.dto.PageResponse;
import com.xdp.lib.utils.Loggable;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
public class NoticeConfigService implements Loggable {
    @Value("${nspace.service.config.URL:nothing}")
    public String ConfigURL;
    @Value("${nspace.service.config.key:nothing}")
    public String ConfigKey;

    protected HttpHeaders getRequest(String requestUserId, long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("key", ConfigKey);
        headers.set("uid", requestUserId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("Content-Type","application/json;charset=UTF-8");
        return headers;
    }

    public List<NoticeConfigTemplateDto> getTemplates(String userId, long companyId, String application, String channel, String code, String locale) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getRequest(userId, companyId);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(headers);
        String uri = ConfigURL + "/notice-config/search?application=" + application + "&code=" + code + "&channel=" + channel + "&locale=" + locale;

        ParameterizedTypeReference<BaseResponse<PageResponse<NoticeConfigTemplateDto>>> responseType = new ParameterizedTypeReference<BaseResponse<PageResponse<NoticeConfigTemplateDto>>>(){};

        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.GET, request, responseType);
            BaseResponse<PageResponse<NoticeConfigTemplateDto>> response = (BaseResponse<PageResponse<NoticeConfigTemplateDto>>) res.getBody();
            return response.getData().getContent();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
