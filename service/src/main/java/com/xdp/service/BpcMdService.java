package com.xdp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.lib.utils.HttpUtils;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class BpcMdService {

    @Value("${nspace.service.bpcMd.headers}")
    private String headers;

    @Value("${nspace.service.bpcMd.URL}")
    private String masterDataUrl;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Cacheable(value = "fundResourcesMap", key = "#companyId")
    public Map<String, String> getFundResourcesMapFromList(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);

            httpHeaders.setContentType(MediaType.APPLICATION_JSON);

            JsonObject requestBody = new JsonObject();
            requestBody.put("status", 1);
            requestBody.put("search", (String) null);
            requestBody.put("codes", new JsonArray());
            JsonArray tagsArray = new JsonArray();
            tagsArray.add("fund");
            requestBody.put("tags", tagsArray);

            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), httpHeaders);

            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/dimension/get-all")
                    .toUriString();

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode dataNode = root.path("data");

                // If data is an array, convert to List first then to Map
                List<JsonNode> dataList = objectMapper.convertValue(dataNode,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, JsonNode.class));

                Map<String, String> resultMap = new HashMap<>();
                for (JsonNode item : dataList) {
                    // Assuming each item has "code" and "name" fields
                    String code = item.path("code").asText();
                    String name = item.path("name").asText();
                    if (!code.isEmpty()) {
                        resultMap.put(code, name);
                    }
                }
                return resultMap;
            }
            return Collections.emptyMap();
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }
}
