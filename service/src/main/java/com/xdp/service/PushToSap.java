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

    @Value("${nspace.service.bsrSyncData.headers:{\"key\":\"test\",\"cid\":0,\"uid\":\"system\"}}")
    public String headers;

    @Value("${nspace.service.bsrSyncData.URL:http://api.gateway.svc.cluster.local:8082/nspace/bsr}")
    public String uri;

    public void pushData(Long cid, String uid, String locale, JsonObject payload, String url) {
        String fullUrl = this.uri + url;
        this.pushDataRaw(cid, uid, locale, payload, fullUrl);
    }

    public void pushDataRaw(Long cid, String uid, String locale, JsonObject payload, String url) {
        String fullUrl;
        try {
            JsonObject headers = new JsonObject(this.headers);
            headers.put("cid", cid);
            headers.put("uid", uid);
            headers.put("Accept-Language", locale);
            HttpHeaders httpHeaders = HttpUtils.of(headers);

            HttpEntity httpEntity = HttpUtils.createRequestEntity(HttpMethod.POST, httpHeaders, payload);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    httpEntity,
                    String.class);

        } catch (Exception var11) {
            String responseBody = ((HttpClientErrorException) var11).getResponseBodyAsString();
            JsonObject response = new JsonObject(responseBody);
            fullUrl = response.getString("message");
            if (!StringUtils.isEmpty(fullUrl) & fullUrl.contains("BusinessException") && fullUrl.indexOf(":") > 0) {
                fullUrl = fullUrl.substring(fullUrl.indexOf(":") + 1).trim();
            }

            throw new BusinessException(fullUrl);

        }
    }
}
