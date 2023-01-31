package com.xdp.extern;

import com.xdp.dto.UserInfoDto;
import com.xdp.lib.dto.BaseResponse;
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

@Service
@Log4j2
@RequiredArgsConstructor
public class UserExternService implements Loggable {
    @Value("${nspace.service.user.URL:nothing}")
    public String UserURL;
    @Value("${nspace.service.user.key:nothing}")
    public String UserKey;

    protected HttpHeaders getRequest(String requestUserId, long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("key", UserKey);
        headers.set("uid", requestUserId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("Content-Type","application/json;charset=UTF-8");
        return headers;
    }

    public UserInfoDto getUserInfoByUserName(String userId, long companyId, String userName) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getRequest(userId, companyId);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(headers);
        String uri = UserURL + "/user/by-username/" + userName;

        ParameterizedTypeReference<BaseResponse<UserInfoDto>> responseType = new ParameterizedTypeReference<BaseResponse<UserInfoDto>>(){};

        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.GET, request, responseType);
            BaseResponse<UserInfoDto> response = (BaseResponse<UserInfoDto>) res.getBody();
            return response.getData();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
