package com.xdp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.ItemDto;
import com.xdp.dto.externalapi.ExternalItemDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.utils.HttpUtils;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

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
            // Thiết lập Header
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);

            // Gọi API GET "/item/list" và nhận response dưới dạng String
            ResponseEntity<String> response = restTemplate.exchange(
                    masterDataUrl + "/item/list",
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
}
