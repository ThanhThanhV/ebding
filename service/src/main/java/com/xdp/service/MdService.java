package com.xdp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.externalapi.ExternalCurrencyDto;
import com.xdp.dto.externalapi.ExternalItemDto;
import com.xdp.dto.externalapi.ProjectDto;
import com.xdp.lib.utils.HttpUtils;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.List;

@RequiredArgsConstructor
@Service
public class MdService {

    @Value("${nspace.service.bsrMasterData.headers}")
    private String headers;

    @Value("${nspace.service.bsrMasterData.URL}")
    private String masterDataUrl;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();


    public List<ExternalItemDto> getAllItems(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/item/all")
                    .queryParam("status", 1)
                    .toUriString();
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class
            );

            // Kiểm tra response
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // Chuyển response String thành JsonNode để lấy "data"
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode dataNode = root.path("data"); // Lấy node "data"

                // Convert dataNode thành List<ItemDto>
                return objectMapper.convertValue(dataNode,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, ExternalItemDto.class));
            }
            return Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<ProjectDto> getAllProject(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/project/get-all")
                    .queryParam("status", 1)
                    .toUriString();
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class
            );

            // Kiểm tra response
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // Chuyển response String thành JsonNode để lấy "data"
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode dataNode = root.path("data"); // Lấy node "data"

                // Convert dataNode thành List<ItemDto>
                return objectMapper.convertValue(dataNode,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, ProjectDto.class));
            }
            return Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<ExternalCurrencyDto> getAllCurrency(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/currency/all")
                    .toUriString();
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class
            );
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode dataNode = root.path("data");
                return objectMapper.convertValue(dataNode,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, ExternalCurrencyDto.class));
            }
            return Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
