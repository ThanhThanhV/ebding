package com.xdp.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.ItemDetailDto;
import com.xdp.dto.ItemDto;
import com.xdp.dto.ItemGroupDto;
import com.xdp.lib.utils.HttpUtils;
import io.vertx.core.json.JsonObject;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Danh mục hàng hoá MD mới (bàn giao API danh mục 20/11/2026): bảng item qua /v2/item, nhóm/xuất xứ qua /v2/category.
 *
 * <p>Id hàng ở đây KHÁC id danh mục cũ ebidding-md-v2 (/item/all) và scm_item (/scm/item): MD hợp nhất dữ liệu giữ
 * nguyên MÃ, ánh xạ lại id. Nơi nối hai danh mục phải nối theo mã.
 *
 * <p>Lỗi gọi MD ⇒ trả rỗng và log; bên gọi quyết định chặn hay bỏ qua.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ItemCatalogV2Service {

    public static final String GOODS_GROUP = "goods-group";
    public static final String GOODS_ORIGIN = "goods-origin";
    private static final int MAX_BATCH = 500; // mỗi lần gọi /v2/item/attributes/lookup tối đa 500 id

    static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .findAndRegisterModules();

    @Value("${nspace.service.bsrMasterData.headers}")
    private String headers;

    @Value("${nspace.service.md.URL}")
    private String md;

    private final RestTemplate restTemplate;
    private final UnitNameResolver unitNameResolver;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Item {
        private Long id;
        private String code;
        private String name;
        private String unit;
        private Integer status;
        private Long goodsGroupId;
        private String goodsGroupCode;
        private String goodsGroupName;
        private Long goodsOriginId;
        private Long goodsTypeId;
        private String goodsTypeCode;
        private String goodsTypeName;
    }

    /**
     * Hàng MD mới theo cấu trúc {@link ItemDto} của danh mục cũ ebidding-md-v2, để các hàm đang đọc
     * code/name/unitId/itemGroupId/itemDetails đổi nguồn mà không đổi logic:
     * unitId = id ĐVT tra theo MÃ ĐVT; itemGroupId = goodsGroupId; itemType = goodsTypeId;
     * itemDetails = thuộc tính (indicator = tên thuộc tính, value = các giá trị) khi {@code withAttributes}.
     *
     * @param status null/-1 = mọi trạng thái (tra dữ liệu đã lưu), 1 = đang dùng
     */
    public List<ItemDto> legacyItems(Long cid, Integer status, boolean withAttributes) {
        List<Item> items = listItems(cid, status);
        UnitNames unitNames = unitNameResolver.forCompany(cid);
        List<ItemDto> out = items.stream().map(i -> {
            ItemDto dto = new ItemDto();
            dto.setId(i.getId());
            dto.setCode(i.getCode());
            dto.setName(i.getName());
            dto.setStatus(i.getStatus());
            dto.setUnitId(unitNames.idOfCode(i.getUnit()));
            dto.setItemGroupId(i.getGoodsGroupId());
            dto.setItemType(i.getGoodsTypeId());
            dto.setItemDetails(new ArrayList<>());
            dto.setItemOrginDtos(List.of());
            return dto;
        }).toList();
        return withAttributes ? fillAttributes(cid, out) : out;
    }

    /** Danh sách gọn [{id, code, name, unit}] hàng đang dùng — cho cổng nhà cung cấp (API public). */
    public List<Map<String, Object>> simpleList(Long cid) {
        return listItems(cid, 1).stream()
                .filter(i -> i.getId() != null && i.getCode() != null)
                .map(i -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", i.getId());
                    m.put("code", i.getCode());
                    m.put("name", i.getName());
                    m.put("unit", i.getUnit());
                    return m;
                })
                .toList();
    }

    /** Nạp thuộc tính (itemDetails) cho đúng các hàng truyền vào — tránh gọi thuộc tính cho cả danh mục. */
    public List<ItemDto> fillAttributes(Long cid, List<ItemDto> items) {
        if (items == null || items.isEmpty()) return items;
        Map<Long, List<Attribute>> attrs = attributes(cid, items.stream().map(ItemDto::getId).toList());
        for (ItemDto dto : items) {
            List<ItemDetailDto> details = new ArrayList<>();
            for (Attribute a : attrs.getOrDefault(dto.getId(), List.of())) {
                String values = a.getValues() == null ? "" : a.getValues().stream()
                        .filter(v -> v != null && !v.toString().isBlank()).map(Object::toString)
                        .collect(Collectors.joining(", "));
                if (values.isBlank()) continue;
                ItemDetailDto d = new ItemDetailDto();
                d.setIndicator(a.getName() != null ? a.getName() : a.getCode());
                d.setValue(values);
                d.setItemId(dto.getId());
                details.add(d);
            }
            dto.setItemDetails(details);
        }
        return items;
    }

    /** Nhóm hàng (category goods-group của MD mới) theo cấu trúc {@link ItemGroupDto} của danh mục cũ. */
    public List<ItemGroupDto> legacyItemGroups(Long cid) {
        return categories(cid, GOODS_GROUP).values().stream().map(c -> {
            ItemGroupDto g = new ItemGroupDto();
            g.setId(c.getId());
            g.setCode(c.getCode());
            g.setName(c.getName());
            g.setParentId(c.getParentId());
            return g;
        }).toList();
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Category {
        private Long id;
        private Long parentId;
        private String type;
        private String code;
        private String name;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Attribute {
        private Long itemId;
        private String code;
        private String name;
        private List<Object> values;
    }

    /** Toàn bộ hàng hoá của công ty; {@code status} null/-1 = mọi trạng thái (giữ tên hàng ngừng dùng cho dữ liệu cũ). */
    public List<Item> listItems(Long cid, Integer status) {
        Map<String, Object> body = new HashMap<>();
        body.put("keyword", "");
        body.put("status", status == null ? -1 : status);
        return readList(post(cid, "/v2/item/list", body), Item.class);
    }

    public Map<String, Item> itemsByCode(Long cid) {
        return listItems(cid, -1).stream()
                .filter(i -> i.getCode() != null && i.getId() != null)
                .collect(Collectors.toMap(Item::getCode, Function.identity(), (a, b) -> a, LinkedHashMap::new));
    }

    public Map<Long, Item> itemsById(Long cid) {
        return listItems(cid, -1).stream()
                .filter(i -> i.getId() != null)
                .collect(Collectors.toMap(Item::getId, Function.identity(), (a, b) -> a, LinkedHashMap::new));
    }

    /**
     * Lĩnh vực mua sắm (item.shopping_sector) theo mã hàng: {@code POST /v2/item/find-map-by-codes}, tối đa 500 mã/lần,
     * gồm cả hàng ngừng dùng. Chỉ tra các mã truyền vào (không tải cả danh mục). Mã không có / chưa gán lĩnh vực ⇒ không có trong map.
     */
    public Map<String, Long> shoppingSectorsByCodes(Long cid, Collection<String> codes) {
        if (codes == null) return Map.of();
        List<String> distinct = codes.stream().filter(c -> c != null && !c.isBlank()).distinct().toList();
        Map<String, Long> out = new HashMap<>();
        for (int i = 0; i < distinct.size(); i += MAX_BATCH) {
            JsonNode data = post(cid, "/v2/item/find-map-by-codes", distinct.subList(i, Math.min(i + MAX_BATCH, distinct.size())));
            if (data == null || !data.isObject()) continue;
            data.fields().forEachRemaining(e -> {
                JsonNode sector = e.getValue().path("shoppingSector");
                if (sector.canConvertToLong()) out.put(e.getKey(), sector.asLong());
            });
        }
        return out;
    }

    /** Id hàng mới theo mã (bỏ mã không có trong danh mục). */
    public Map<String, Long> idsByCodes(Long cid, Collection<String> codes) {
        if (codes == null || codes.isEmpty()) return Map.of();
        Map<String, Item> byCode = itemsByCode(cid);
        Map<String, Long> out = new LinkedHashMap<>();
        codes.stream().filter(Objects::nonNull).distinct().forEach(code -> {
            Item item = byCode.get(code);
            if (item != null) out.put(code, item.getId());
        });
        return out;
    }

    /** Id hàng có mã hoặc tên chứa {@code term} (không phân biệt hoa thường), chỉ hàng đang dùng. */
    public List<Long> searchIds(Long cid, String term) {
        if (term == null || term.isBlank()) return List.of();
        String q = term.trim().toLowerCase(Locale.ROOT);
        return listItems(cid, 1).stream()
                .filter(i -> (i.getCode() != null && i.getCode().toLowerCase(Locale.ROOT).contains(q))
                        || (i.getName() != null && i.getName().toLowerCase(Locale.ROOT).contains(q)))
                .map(Item::getId)
                .filter(Objects::nonNull)
                .toList();
    }

    /** Category theo type (goods-group, goods-origin...), mọi trạng thái, khoá theo id. */
    public Map<Long, Category> categories(Long cid, String type) {
        Map<String, Object> body = new HashMap<>();
        body.put("types", List.of(type));
        body.put("keyword", "");
        body.put("status", -1);
        body.put("application", "md-service");
        return readList(post(cid, "/v2/category/list", body), Category.class).stream()
                .filter(c -> c.getId() != null)
                .collect(Collectors.toMap(Category::getId, Function.identity(), (a, b) -> a));
    }

    /** Tên nhóm từ gốc xuống nhóm {@code groupId} (theo parentId), tối đa 20 cấp chống vòng lặp. */
    public static List<String> groupHierarchyNames(Long groupId, Map<Long, Category> groups) {
        LinkedList<String> names = new LinkedList<>();
        Long cur = groupId;
        int guard = 0;
        while (cur != null && guard++ < 20) {
            Category c = groups.get(cur);
            if (c == null) break;
            names.addFirst(c.getName() == null ? "" : c.getName());
            cur = c.getParentId();
        }
        return names;
    }

    /** Thuộc tính đang dùng theo id hàng mới, gọi theo lô ≤ 500 id. */
    public Map<Long, List<Attribute>> attributes(Long cid, Collection<Long> itemIds) {
        Map<Long, List<Attribute>> out = new HashMap<>();
        if (itemIds == null || itemIds.isEmpty()) return out;
        List<Long> ids = itemIds.stream().filter(Objects::nonNull).filter(id -> id > 0).distinct().toList();
        for (int i = 0; i < ids.size(); i += MAX_BATCH) {
            Map<String, Object> body = new HashMap<>();
            body.put("itemIds", ids.subList(i, Math.min(ids.size(), i + MAX_BATCH)));
            body.put("status", 1);
            JsonNode data = post(cid, "/v2/item/attributes/lookup", body);
            if (data == null || !data.isObject()) continue;
            data.fields().forEachRemaining(e -> {
                try {
                    Long itemId = Long.valueOf(e.getKey());
                    out.put(itemId, Arrays.asList(MAPPER.treeToValue(e.getValue(), Attribute[].class)));
                } catch (Exception ex) {
                    log.warn("attributes lookup: bỏ qua item {}: {}", e.getKey(), ex.getMessage());
                }
            });
        }
        return out;
    }

    /** "Tên: giá trị, giá trị; Tên: giá trị" — bỏ thuộc tính không có giá trị. */
    public static String formatAttributes(List<Attribute> attrs) {
        if (attrs == null) return "";
        return attrs.stream()
                .map(a -> {
                    String values = a.getValues() == null ? "" : a.getValues().stream()
                            .filter(v -> v != null && !v.toString().isBlank())
                            .map(Object::toString)
                            .collect(Collectors.joining(", "));
                    if (values.isBlank()) return null;
                    return (a.getName() != null ? a.getName() : a.getCode()) + ": " + values;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.joining("; "));
    }

    /** Giá trị thuộc tính đầu tiên có mã hoặc tên khớp một trong {@code keys} (không phân biệt hoa thường). */
    public static String attributeValue(List<Attribute> attrs, String... keys) {
        if (attrs == null) return "";
        Set<String> wanted = Arrays.stream(keys).map(k -> k.toLowerCase(Locale.ROOT)).collect(Collectors.toSet());
        return attrs.stream()
                .filter(a -> (a.getCode() != null && wanted.contains(a.getCode().toLowerCase(Locale.ROOT)))
                        || (a.getName() != null && wanted.contains(a.getName().trim().toLowerCase(Locale.ROOT))))
                .map(a -> a.getValues() == null ? "" : a.getValues().stream()
                        .filter(Objects::nonNull).map(Object::toString).collect(Collectors.joining(", ")))
                .filter(v -> !v.isBlank())
                .findFirst()
                .orElse("");
    }

    private JsonNode post(Long cid, String path, Object body) {
        String url = md + path;
        try {
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", cid);
            if (headerObj.getValue("uid") == null) {
                headerObj.put("uid", "system");
            }
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            // Nhận String: ngày của MD có dạng "+0700" mà converter mặc định không đọc được (xem MdService.getVendorById)
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST,
                    new HttpEntity<>(body, httpHeaders), String.class);
            if (response.getBody() == null) return null;
            JsonNode root = MAPPER.readTree(response.getBody());
            JsonNode data = root.path("data");
            if (data.isMissingNode() || data.isNull()) {
                log.warn("MD {} cid={} không trả data: {}", path, cid, root.path("message").asText(""));
                return null;
            }
            return data;
        } catch (Exception e) {
            log.error("Gọi MD {} cid={} lỗi: {}", path, cid, e.getMessage());
            return null;
        }
    }

    private static <T> List<T> readList(JsonNode data, Class<T> type) {
        if (data == null || !data.isArray()) return List.of();
        List<T> out = new ArrayList<>(data.size());
        for (JsonNode n : data) {
            try {
                out.add(MAPPER.treeToValue(n, type));
            } catch (Exception e) {
                log.warn("Bỏ qua dòng MD không đọc được ({}): {}", type.getSimpleName(), e.getMessage());
            }
        }
        return out;
    }
}
