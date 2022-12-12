package com.xdp.service;

import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.HttpUtils;
import io.vertx.core.json.JsonObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class PushToSap {

    @Value("${nspace.service.bsr.headers:{\"key\":\"test\",\"cid\":0,\"uid\":\"system\"}}")
    public String headers;

    @Value("${nspace.service.bsr.url:http://api.gateway.svc.cluster.local:8082/nspace/storage}")
    public String uri;

    public void pushData(Long cid, String uid, String locale, JsonObject payload, String url) {
        String message;
        try {
            JsonObject headers = new JsonObject(this.headers);
            headers.put("cid", cid);
            headers.put("uid", uid);
            headers.put("Accept-Language", locale);
            HttpHeaders httpHeaders = HttpUtils.of(headers);

            HttpEntity httpEntity = HttpUtils.createRequestEntity(HttpMethod.POST, httpHeaders, payload);
            message = this.uri + url;

            message = "http://localhost:8093/eprocure-to-sap/push-rfq";

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    message,
                    HttpMethod.POST,
                    httpEntity,
                    String.class);

        } catch (Exception var11) {
            String responseBody = ((HttpClientErrorException) var11).getResponseBodyAsString();
            JsonObject response = new JsonObject(responseBody);
            message = response.getString("message");
            if (!StringUtils.isEmpty(message) & message.contains("BusinessException") && message.indexOf(":") > 0) {
                message = message.substring(message.indexOf(":") + 1).trim();
            }

            throw new BusinessException(message);

        }
    }
}
