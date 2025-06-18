package com.xdp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.*;
import com.xdp.dto.externalapi.ExternalCurrencyDto;
import com.xdp.dto.externalapi.ExternalItemDto;
import com.xdp.dto.externalapi.ProjectDto;
import com.xdp.dto.externalapi.ZoneDto;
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

import java.util.*;

@RequiredArgsConstructor
@Service
public class MdService {

    @Value("${nspace.service.bsrMasterData.headers}")
    private String headers;

    @Value("${nspace.service.bsrMasterData.URL}")
    private String masterDataUrl;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();


    public List<ItemDto> getAllItems(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/item/all")
                    .queryParam("status", 1)
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<ItemDto>>>() {};
            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType
            );
            List<ItemDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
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

    public CurrencyDto getCurrencyById (Long cid, String id) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/currency/" + id)
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<CurrencyDto>>() {};
            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType
            );
            CurrencyDto result = new CurrencyDto();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return new CurrencyDto();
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

    public List<UserInfoDto> getEmployee(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/employee?page=0&size=9999")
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
                JsonNode content = dataNode.path("content");
                return objectMapper.convertValue(content,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, UserInfoDto.class));
            }
            return Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }


    public List<ZoneDto> getAllZone(Long companyId, List<Long> ids) {
        try {
            var idsParam = ids != null ? String.join(",", ids.stream().map(String::valueOf).toArray(String[]::new)) : null;
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/zone/list")
                    .toUriString();
            if (ids != null) {
                url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/zone/list").queryParam("ids", idsParam)
                        .toUriString();
            }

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
                        objectMapper.getTypeFactory().constructCollectionType(List.class, ZoneDto.class));
            }
            return Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<VendorDto> listVendor(Long cid) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/vendor/all").queryParam("status", 1)
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<VendorDto>>>() {
        };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType
            );
                List<VendorDto> result = new ArrayList<>();
                var body = response.getBody();
                result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }


    public List<OrganizationDto> listOrg(Long cid, List<Long> ids) {
        try {
            var idsParam = ids != null ? String.join(",", ids.stream().map(String::valueOf).toArray(String[]::new)) : null;
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/organization/list")
                    .toUriString();
            if (ids != null) {
                url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/organization/list").queryParam("ids", idsParam)
                        .toUriString();
            }
            var responseType = new ParameterizedTypeReference<BaseResponse<List<OrganizationDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType
            );
            List<OrganizationDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<UnitDto> listUnit(Long cid) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/unit/get-all")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<UnitDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType
            );
            List<UnitDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<ItemGroupDto> listItemGroup(Long cid) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/item-group/all").queryParam("status", 1)
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<ItemGroupDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType
            );
            List<ItemGroupDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<ItemLevelDto> listItemLevel(Long cid) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/item-level/all")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<ItemLevelDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType
            );
            List<ItemLevelDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<ItemDetaiDto> listItemDetailDto(Long cid) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/item/get-all-item-detail")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<ItemDetaiDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType
            );
            List<ItemDetaiDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<ItemOriginDto> listItemOriginDto(Long cid) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/item/get-all-item-origin")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<ItemOriginDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType
            );
            List<ItemOriginDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<PlaceOfOriginDto> listPlaceOfOriginDto(Long cid) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/place-of-origin/get-all")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<PlaceOfOriginDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType
            );
            List<PlaceOfOriginDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<OriginDto> listOriginDto(Long cid) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromHttpUrl(masterDataUrl + "/origin/get-all")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<OriginDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType
            );
            List<OriginDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

}
