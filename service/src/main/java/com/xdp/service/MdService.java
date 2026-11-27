package com.xdp.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.*;
import com.xdp.dto.externalapi.ExternalCurrencyDto;
import com.xdp.dto.externalapi.ProjectDto;
import com.xdp.dto.externalapi.ZoneDto;
import com.xdp.dto.fm.AccountDTO;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.utils.HttpUtils;
import com.xdp.md.sdk.dto.UnitDTO;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@Slf4j
public class MdService {

    @Value("${nspace.service.bsrMasterData.headers}")
    private String headers;

    @Value("${nspace.service.bsrMasterData.URL}")
    private String masterDataUrl;

    @Value("${nspace.service.md.URL}")
    private String masterDataGeneralUrl;

    @Value("${nspace.service.bpcMd.URL}")
    private String bpcMdUrl;

    @Value("${nspace.service.project.URL}")
    private String projectUrl;

    @Value("${nspace.service.course.URL}")
    private String courseUrl;

    @Value("${nspace.service.sale.URL}")
    private String saleUrl;


    @Value("${nspace.service.md.URL}")
    private String md;


    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<ItemDto> getAllItems(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/item/all")
                    .queryParam("status", 1)
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<ItemDto>>>() {
            };
            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
            List<ItemDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /**
     * Danh mục hàng hoá đang dùng (status = 1) cho sheet dữ liệu của file mẫu nhập Excel YCMS.
     *
     * <p>Đọc MD mới {@code POST /v2/item/list} (bảng item) theo tài liệu bàn giao API danh mục 20/11/2026 — cùng nguồn với
     * màn Hàng hoá ui-md và dropdown hàng trên màn YCMS. API cũ {@code GET /scm/item/list} đọc bảng scm_item (deprecated),
     * không có hàng tạo mới ở ui-md.
     *
     * <p>API v2 bắt buộc header uid; ngày trả về có thể dạng "+0700" nên nhận String rồi map bằng LENIENT_MAPPER.
     */
    public List<ItemScmDto> getDataSheet(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            if (headerObj.getValue("uid") == null) {
                headerObj.put("uid", "system");
            }
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> body = new HashMap<>();
            body.put("keyword", "");
            body.put("status", 1);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, httpHeaders);

            String url = UriComponentsBuilder.fromUriString(md + "/v2/item/list").toUriString();
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);
            if (response.getBody() == null) {
                return Collections.emptyList();
            }
            JsonNode dataNode = LENIENT_MAPPER.readTree(response.getBody()).path("data");
            if (!dataNode.isArray()) {
                log.warn("getDataSheet cid={}: /v2/item/list không trả mảng data: {}", companyId,
                        LENIENT_MAPPER.readTree(response.getBody()).path("message").asText(""));
                return Collections.emptyList();
            }
            return Arrays.asList(LENIENT_MAPPER.treeToValue(dataNode, ItemScmDto[].class));
        } catch (Exception e) {
            log.error("getDataSheet cid={} lỗi: {}", companyId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public List<OrgDto> getOrgList(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);

            String url = UriComponentsBuilder.fromUriString(md + "/hcm_org/list")
                    .toUriString();

            var responseType = new ParameterizedTypeReference<BaseResponse<List<OrgDto>>>() {
            };
            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
            List<OrgDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;

        } catch (Exception e) {
            e.printStackTrace();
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
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/project/get-all")
                    .queryParam("status", 1)
                    .toUriString();
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class);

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

    public CurrencyDto getCurrencyById(Long cid, String id) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/currency/" + id)
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<CurrencyDto>>() {
            };
            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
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
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/currency/all")
                    .toUriString();
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class);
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

    public Map<String, Map<String, Object>> teamsMap(Long companyId) {
        try {
            // Create request body that matches DeploymentTeamCommand structure
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("search", ""); // Empty search or null

            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, httpHeaders);

            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/deployment-team/filter-team")
                    .toUriString();
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode dataNode = root.path("data");

                Map<String, Map<String, Object>> teamsMap = new HashMap<>();

                if (dataNode.isArray()) {
                    for (JsonNode teamNode : dataNode) {
                        String teamId = teamNode.path("id").asText();
                        String teamName = teamNode.path("name").asText();

                        Map<String, Object> teamData = new HashMap<>();
                        teamData.put("id", teamId);
                        teamData.put("code", teamNode.path("code").asText());
                        teamData.put("name", teamName);
                        teamData.put("status", teamNode.path("status").asInt());
                        teamData.put("createBy", teamNode.path("createBy").asText());
                        teamData.put("createDate", teamNode.path("createDate").asText());
                        teamData.put("updateBy", teamNode.path("updateBy").asText());
                        teamData.put("modifiedDate", teamNode.path("modifiedDate").asText());
                        teamData.put("version", teamNode.path("version").asInt());
                        teamData.put("priceEstimate", teamNode.path("priceEstimate").asText());
                        teamData.put("description", teamNode.path("description").asText());

                        teamsMap.put(teamName, teamData);
                    }
                }

                return teamsMap;
            }
            return new HashMap<>();
        } catch (Exception e) {
            System.err.println("Error in teamsMap: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public List<UserInfoDto> getEmployee(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/employee?page=0&size=9999")
                    .toUriString();
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class);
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
    public List<UserInfoDto> getEmployeeId(Long companyId, List<String> ids) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");

            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);

            // build URL có thêm ids
            UriComponentsBuilder builder = UriComponentsBuilder
                    .fromUriString(masterDataUrl + "/employee/list");

            if (ids != null && !ids.isEmpty()) {
                for (String id : ids) {
                    builder.queryParam("ids", id);
                }
            }

            String url = builder.toUriString();

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode content = root.path("data");

                // Nếu content không tồn tại hoặc không phải array → return empty list
                if (content == null || !content.isArray()) {
                    return Collections.emptyList();
                }

                List<UserInfoDto> userInfoDtoList = objectMapper.convertValue(
                        content,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, UserInfoDto.class)
                );

                return userInfoDtoList != null ? userInfoDtoList : Collections.emptyList();
            }

            return Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }


    public List<ZoneDto> getAllZone(Long companyId, List<Long> ids) {
        try {
            var idsParam = ids != null ? String.join(",", ids.stream().map(String::valueOf).toArray(String[]::new))
                    : null;
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/zone/list")
                    .toUriString();
            if (ids != null) {
                url = UriComponentsBuilder.fromUriString(masterDataUrl + "/zone/list").queryParam("ids", idsParam)
                        .toUriString();
            }

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class);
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
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/vendor/all").queryParam("status", 1)
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<VendorDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
            List<VendorDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<Vendor2Dto> listVendor2(Long cid) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/vendor/all").queryParam("status", 1)
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<Vendor2Dto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
            List<Vendor2Dto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<OrganizationDto> listOrg(Long cid, List<Long> ids) {
        try {
            var idsParam = ids != null ? String.join(",", ids.stream().map(String::valueOf).toArray(String[]::new))
                    : null;
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/organization/list")
                    .toUriString();
            if (ids != null) {
                url = UriComponentsBuilder.fromUriString(masterDataUrl + "/organization/list").queryParam("ids", idsParam)
                        .toUriString();
            }
            var responseType = new ParameterizedTypeReference<BaseResponse<List<OrganizationDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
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
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/unit/get-all")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<UnitDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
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
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/item-group/all").queryParam("status", 1)
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<ItemGroupDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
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
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/item-level/all")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<ItemLevelDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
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
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/item/get-all-item-detail")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<ItemDetaiDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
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
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/item/get-all-item-origin")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<ItemOriginDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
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
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/place-of-origin/get-all")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<PlaceOfOriginDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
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
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/origin/get-all")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<OriginDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
            List<OriginDto> result = new ArrayList<>();
            var body = response.getBody();
            result = body.getData();
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<BankDto> getAllBanks(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/bank/list")
                    .queryParam("status", 1)
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<BankDto>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);

            List<BankDto> result = new ArrayList<>();
            var body = response.getBody();
            if (body != null) {
                result = body.getData();
            }
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public BankDto getBankById(Long companyId, Long bankId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/bank/" + bankId)
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<BankDto>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);

            var body = response.getBody();
            return body != null ? body.getData() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Lấy danh sách tất cả ngân hàng từ MD-General service
     */
    public List<BankGeneralDto> getAllBanksGeneral(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);

            String url = UriComponentsBuilder.fromUriString(masterDataGeneralUrl + "/bank/list")
                    .queryParam("status", 1)
                    .toUriString();

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode dataNode = root.path("data");

                if (dataNode.isArray()) {
                    return objectMapper.convertValue(dataNode,
                            objectMapper.getTypeFactory().constructCollectionType(List.class, BankGeneralDto.class));
                }
            }
            return Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<AccountDTO> listBudget(Long cid) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            Map<String, Object> map = new HashMap<>();
            map.put("codes", new ArrayList<>());
            map.put("status", 1);
            map.put("tags", List.of("fund"));
            HttpEntity request = new HttpEntity<>(map, httpHeaders);

            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(bpcMdUrl + "/account/get-all");
            // bpc-md trả createDate/modifiedDate dạng "+0700" — converter mặc định không đọc được Instant này, ném lỗi và
            // trước đây bị nuốt ⇒ file mẫu nhập Excel YCMS mất cột khoản mục ngân sách. Nhận String rồi map bằng
            // LENIENT_MAPPER (như getVendorById).
            ResponseEntity<String> response = restTemplate.exchange(
                    builder.buildAndExpand().toUri(), HttpMethod.POST, request, String.class);
            if (response.getBody() == null) {
                return new ArrayList<>();
            }
            JsonNode dataNode = LENIENT_MAPPER.readTree(response.getBody()).path("data");
            if (!dataNode.isArray()) {
                log.warn("listBudget cid={}: bpc-md không trả mảng data: {}", cid,
                        LENIENT_MAPPER.readTree(response.getBody()).path("message").asText(""));
                return new ArrayList<>();
            }
            return new ArrayList<>(Arrays.asList(LENIENT_MAPPER.treeToValue(dataNode, AccountDTO[].class)));
        } catch (Exception e) {
            log.error("listBudget cid={} lỗi: {}", cid, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public List<ExternalCurrencyDto> getAllCurrencyMDM(Long companyId) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);

            String url = UriComponentsBuilder.fromUriString(masterDataGeneralUrl + "/unit/is-currency")
                    .toUriString();

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class);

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

    public List<UnitDTO> listUnitMDM(Long cid) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromUriString(masterDataGeneralUrl + "/unit/list")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<List<UnitDTO>>>() {
            };

            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    responseType);
            var body = response.getBody();
            if (body == null)
                return new ArrayList<>();
            return body.getData();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public VendorDto getVendorById(Long cid, String id) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
            String url = UriComponentsBuilder.fromUriString(masterDataUrl + "/vendor/get-by-id/" + id)
                    .toUriString();
            // md trả ngày dạng "2025-08-20T09:10:56+0700" (offset không có ":") — converter mặc định của
            // RestTemplate không đọc được Instant này → nhận String rồi tự map bằng LENIENT_MAPPER.
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class);

            if (response.getBody() == null)
                return null;
            JsonNode dataNode = LENIENT_MAPPER.readTree(response.getBody()).path("data");
            if (dataNode.isMissingNode() || dataNode.isNull())
                return null;
            return LENIENT_MAPPER.treeToValue(dataNode, VendorDto.class);
        } catch (Exception e) {
            log.error("getVendorById({}) lỗi: {}", id, e.getMessage());
            return null;
        }
    }

    /** ObjectMapper đọc Instant cả "+0700", "+07:00", "Z", không có offset (coi là giờ VN); bỏ qua field lạ. */
    private static final ObjectMapper LENIENT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .registerModule(new com.fasterxml.jackson.databind.module.SimpleModule()
                    .addDeserializer(java.time.Instant.class, new LenientInstantDeserializer()));

    static class LenientInstantDeserializer extends com.fasterxml.jackson.databind.JsonDeserializer<java.time.Instant> {
        @Override
        public java.time.Instant deserialize(com.fasterxml.jackson.core.JsonParser p,
                                             com.fasterxml.jackson.databind.DeserializationContext ctxt)
                throws java.io.IOException {
            if (p.currentToken() == com.fasterxml.jackson.core.JsonToken.VALUE_NUMBER_INT) {
                return java.time.Instant.ofEpochMilli(p.getLongValue());
            }
            String s = p.getValueAsString();
            if (s == null || s.isBlank()) return null;
            s = s.trim().replaceFirst("([+-]\\d{2})(\\d{2})$", "$1:$2"); // +0700 -> +07:00
            try {
                return java.time.OffsetDateTime.parse(s).toInstant();
            } catch (Exception ignored) { }
            try {
                return java.time.Instant.parse(s);
            } catch (Exception ignored) { }
            try {
                return java.time.LocalDateTime.parse(s.replace(' ', 'T'))
                        .atZone(java.time.ZoneId.of("Asia/Ho_Chi_Minh")).toInstant();
            } catch (Exception ignored) { }
            try {
                return java.time.LocalDate.parse(s.substring(0, 10))
                        .atStartOfDay(java.time.ZoneId.of("Asia/Ho_Chi_Minh")).toInstant();
            } catch (Exception ignored) { }
            return null;
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void createProjectInvoice(Long cid,
                                     Long projectId,
                                     Long versionId,
                                     Long vendorId,
                                     List<InvoiceItemListDto> list,
                                     Map<String, Object> data) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);

            Map<String, Object> map = new HashMap<>();
            map.put("projectId", projectId);
            map.put("versionId", versionId);
            map.put("invoiceCode", getAsType(data, "invoiceCode", String.class));
            map.put("actualPaymentDate", getAsType(data, "actualPaymentDate", Date.class));
            map.put("invoiceNumber", getAsType(data, "invoiceNumber", String.class));
            map.put("issueDate", getAsType(data, "issueDate", Date.class));
            map.put("purchaseOrderCode", getAsType(data, "purchaseOrderCode", String.class));
            map.put("symbol", getAsType(data, "symbol", String.class));
            map.put("vendorId", vendorId);
            map.put("currencyCode", getAsType(data, "currencyCode", String.class));
            map.put("state", getAsType(data, "state", String.class));
            map.put("invoiceItemListDto", list);


            HttpEntity request = new HttpEntity<>(map, httpHeaders);

            String url = UriComponentsBuilder.fromUriString(projectUrl + "/project-invoice")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<VendorDto>>() {
            };
            log.info("----->url createProjectInvoice: " + url);

            restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    responseType);
        } catch (Exception e) {
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void createProjectInvoiceCourse(Long cid,
                                     Long projectId,
                                     Long versionId,
                                     Long vendorId,
                                     List<InvoiceItemListDto> list,
                                     Map<String, Object> data) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);

            Map<String, Object> map = new HashMap<>();
            map.put("projectId", projectId);
            map.put("versionId", versionId);
            map.put("invoiceCode", getAsType(data, "invoiceCode", String.class));
            map.put("actualPaymentDate", getAsType(data, "actualPaymentDate", Date.class));
            map.put("invoiceNumber", getAsType(data, "invoiceNumber", String.class));
            map.put("issueDate", getAsType(data, "issueDate", Date.class));
            map.put("purchaseOrderCode", getAsType(data, "purchaseOrderCode", String.class));
            map.put("symbol", getAsType(data, "symbol", String.class));
            map.put("vendorId", vendorId);
            map.put("currencyCode", getAsType(data, "currencyCode", String.class));
            map.put("state", getAsType(data, "state", String.class));
            map.put("invoiceItemListDto", list);


            HttpEntity request = new HttpEntity<>(map, httpHeaders);

            String url = UriComponentsBuilder.fromUriString(courseUrl + "/project-invoice")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<VendorDto>>() {
            };
            log.info("----->url createProjectInvoice: " + url);

            restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    responseType);
        } catch (Exception e) {
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void createProjectSaleService(Long cid,
                                           Long projectId,
                                           Long versionId,
                                           Long vendorId,
                                           List<InvoiceItemListDto> list,
                                           Map<String, Object> data) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);

            Map<String, Object> map = new HashMap<>();
            map.put("projectId", projectId);
            map.put("versionId", versionId);
            map.put("invoiceCode", getAsType(data, "invoiceCode", String.class));
            map.put("actualPaymentDate", getAsType(data, "actualPaymentDate", Date.class));
            map.put("invoiceNumber", getAsType(data, "invoiceNumber", String.class));
            map.put("issueDate", getAsType(data, "issueDate", Date.class));
            map.put("purchaseOrderCode", getAsType(data, "purchaseOrderCode", String.class));
            map.put("symbol", getAsType(data, "symbol", String.class));
            map.put("vendorId", vendorId);
            map.put("currencyCode", getAsType(data, "currencyCode", String.class));
            map.put("state", getAsType(data, "state", String.class));
            map.put("invoiceItemListDto", list);


            HttpEntity request = new HttpEntity<>(map, httpHeaders);

                String url = UriComponentsBuilder.fromUriString(saleUrl + "/project-invoice")
                    .toUriString();
            var responseType = new ParameterizedTypeReference<BaseResponse<VendorDto>>() {
            };
            log.info("----->url createProjectSale: " + url);

            restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    responseType);
        } catch (Exception e) {
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T getAsType(Map<String, Object> map, String key, Class<T> type) {
        Object value = map.get(key);
        if (type.isInstance(value)) {
            return (T) value;
        }
        return null;
    }

    public List<EmployeeDto> getByUserMappingIds(Long companyId, List<String> userIds) {
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");

            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = new HashMap<>();
            body.put("userIds", userIds);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, httpHeaders);

            String url = UriComponentsBuilder
                    .fromUriString(masterDataGeneralUrl + "/hcm_employee/getByUserMappingIds")
                    .toUriString();

            var responseType = new ParameterizedTypeReference<BaseResponse<List<EmployeeDto>>>() {
            };

            ResponseEntity<BaseResponse<List<EmployeeDto>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    responseType);

            BaseResponse<List<EmployeeDto>> bodyResponse = response.getBody();
            if (bodyResponse == null || bodyResponse.getData() == null) {
                return Collections.emptyList();
            }

            return bodyResponse.getData();

        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

}
