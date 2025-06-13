package com.xdp.event;

import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BidPackageStateEnum;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.redisson.api.RMapCache;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Component
public class ChangeBidStateListener {
    private static Log log = LogFactory.getLog(ChangeBidStateListener.class);
    private final ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired(required = false)
    private RedissonClient redissonClient;

    @Value("${dbschema:ebidding_service_v2}")
    private String databaseSchema;


    // Cache configuration
    private static final String CACHE_NAME = "biddingTypeCache";
    private static final String CACHE_KEY_ID_PREFIX = "id:";
    private static final String CACHE_KEY_CODE_PREFIX = "code:";

    public ChangeBidStateListener(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @PostPersist
    public void onPostPersist(Object entity) {
        try {
            String tableName = getTableName(entity);
            // Lấy thông tin sau khi tạo entity
            String packageCode = safeToString(getFieldValue(entity, "biddingPackageCode"));
            String packageCodeId = safeToString(getFieldValue(entity, "biddingPackageId"));
            Long companyId = safeToLong(getFieldValue(entity, "companyId"));
            String state = null;
            if (packageCodeId == null) {
                packageCodeId = safeToString(getFieldValue(entity, "referenceObjectId"));
            }
            if (tableName.equals("purchase_order")) { // đơn mua hàng
                String type = safeToString(getFieldValue(entity, "objectType"));
                packageCodeId = safeToString(getFieldValue(entity, "referenceItemId"));
                if (type != null && type.equals("CONTRACT")) {
                    String contractId = safeToString(getFieldValue(entity, "referenceItemId"));
                    packageCodeId = safeToString(getPreviousValueFromDatabase("contract", "referenceObjectId", contractId));
                }
            }

            String biddingType = getBiddingTypeWithCache(packageCodeId, packageCode);
            // Publish event cho entity mới tạo
            switch (tableName.toLowerCase()) {
                case "contract":
                    switch (biddingType) {
                        case "PRIVATE_QUOTATION": // mua sắm nhỏ lẻ
                            break;
                        case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER": // Chào hàng cạnh tranh rút gọn
                            state = BidPackageStateEnum.CONTRACT.getCode();
                            applicationEventPublisher.publishEvent(
                                    new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
                            );
                            break;
                        case "DOMESTIC_OPEN_BIDDING": // thấu thầu rộng rãi
                            break;
                        case "COMPETITIVE_OFFER": // chào hàng cạnh tranh thông thường
                        default:
                            break;
                    }
                    break;
                case "purchase_order":
                    switch (biddingType) {
                        case "PRIVATE_QUOTATION": // mua sắm nhỏ lẻ
                            break;
                        case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER": // Chào hàng cạnh tranh rút gọn
                            state = BidPackageStateEnum.PURCHASE_ORDER.getCode();
                            applicationEventPublisher.publishEvent(
                                    new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
                            );
                            break;
                        case "SHORT_TENDER": // chỉ định thầu rút gọn
                            break;
                        case "DOMESTIC_OPEN_BIDDING": // thấu thầu rộng rãi
                            break;
                        case "COMPETITIVE_OFFER": // chào hàng cạnh tranh thông thường
                        default:
                            break;
                    }
                    break;
                default:
                    break;
            }

        } catch (Exception e) {
            log.error("Error in onPostPersist: ", e);
        }
    }

    // ThreadLocal để lưu previous state
    private static final ThreadLocal<Map<Object, Map<String, Object>>> previousStates =
            new ThreadLocal<Map<Object, Map<String, Object>>>() {
                @Override
                protected Map<Object, Map<String, Object>> initialValue() {
                    return new HashMap<>();
                }
            };

    @PreUpdate
    public void onPreUpdate(Object entity) {
        String tableName = getTableName(entity);
        String fieldToTrack = determineFieldToTrack(tableName);
        Object entityId = getFieldValue(entity, "id");
        Object previousValueFromDb = getPreviousValueFromDatabase(tableName, fieldToTrack, entityId);

        Map<String, Object> entityState = new HashMap<>();
        entityState.put("tableName", tableName);
        entityState.put("fieldToTrack", fieldToTrack);
        entityState.put("previousValue", previousValueFromDb);
        previousStates.get().put(entity, entityState);
    }

    @PostUpdate
    public void onPostUpdate(Object entity) {
        try {
            Map<String, Object> savedState = previousStates.get().get(entity);
            if (savedState == null) return;

            String tableName = (String) savedState.get("tableName");
            String fieldToTrack = (String) savedState.get("fieldToTrack");
            Object previousValue = savedState.get("previousValue");
            Object currentValue = getFieldValue(entity, fieldToTrack);

            if (currentValue != null && currentValue.equals(Constants.APPROVED) && !Objects.equals(previousValue, currentValue)) {
                // Lấy cả packageCode và packageCodeId với nhiều field name options
                String packageCode = safeToString(getFieldValue(entity, "packageCode"));
                String packageCodeId = safeToString(getFieldValue(entity, "packageCodeId"));
                // Thử các field name khác nếu không tìm thấy
                if (packageCode == null) {
                    packageCode = safeToString(getFieldValue(entity, "biddingPackageCode"));
                }
                if (packageCode == null) {
                    packageCode = safeToString(getFieldValue(entity, "biddingCode"));
                }
                if (packageCodeId == null) {
                    packageCodeId = safeToString(getFieldValue(entity, "biddingId"));
                }
                if (packageCodeId == null) {
                    packageCodeId = safeToString(getFieldValue(entity, "biddingPackageId"));
                }
                if (packageCodeId == null) {
                    packageCodeId = safeToString(getFieldValue(entity, "referenceObjectId"));
                }

                if (tableName.equals("aprraisal_vendor_selection_plan")) {
                    Object vendorSelectionPlanId = getFieldValue(entity, "vendorSelectionPlanId");
                    if (vendorSelectionPlanId != null) {
                        packageCode = safeToString(getPreviousValueFromDatabase("vendor_selection_plan", "biddingPackageCode", vendorSelectionPlanId));
                    }
                }

                if (tableName.equals("purchase_order")) { // đơn mua hàng
                    String type = safeToString(getFieldValue(entity, "objectType"));
                    packageCodeId = safeToString(getFieldValue(entity, "referenceItemId"));
                    if (type != null && type.equals("CONTRACT")) {
                        String contractId = safeToString(getFieldValue(entity, "referenceItemId"));
                        packageCodeId = safeToString(getPreviousValueFromDatabase("contract", "referenceObjectId", contractId));
                    }
                }

                Long companyId = safeToLong(getFieldValue(entity, "companyId"));

                // Lấy biddingType từ Redisson cache với cả 2 options
                String biddingType = getBiddingTypeWithCache(packageCodeId, packageCode);

                String state = null;
                switch (tableName) {
                    case "vendor_selection_plan":
                        switch (biddingType) {
                            case "PRIVATE_QUOTATION": // mua sắm nhỏ lẻ
                                state = BidPackageStateEnum.PURCHASE_ORDER.getCode();
                                applicationEventPublisher.publishEvent(
                                        new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
                                );
                                break;
                            case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER": // Chào hàng cạnh tranh rút gọn
                            case "COMPETITIVE_OFFER": // chào hàng cạnh tranh thông thường
                            case "SHORT_TENDER": // chỉ định thầu rút gọn
                                state = BidPackageStateEnum.VENDOR_SELECTION_PLANNING_APPRAISAL.getCode();
                                applicationEventPublisher.publishEvent(
                                        new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
                                );
                                break;
                            case "DOMESTIC_OPEN_BIDDING": // thấu thầu rộng rãi
                                break;
                            default:
                                break;
                        }
                        break;
                    case "aprraisal_vendor_selection_plan":
                        switch (biddingType) {
                            case "PRIVATE_QUOTATION": // mua sắm nhỏ lẻ
                                break;
                            case "SHORT_TENDER": // chỉ định thầu rút gọn
                                state = BidPackageStateEnum.VENDOR_SELECTION_NEGOTIATION.getCode();
                                applicationEventPublisher.publishEvent(
                                        new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
                                );
                                break;
                            case "DOMESTIC_OPEN_BIDDING": // thấu thầu rộng rãi
                                break;
                            case "COMPETITIVE_OFFER": // chào hàng cạnh tranh thông thường
                            case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER": // Chào hàng cạnh tranh rút gọn
                                state = BidPackageStateEnum.RFP_DOCUMENT.getCode();
                                applicationEventPublisher.publishEvent(
                                        new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
                                );
                                break;
                            default:
                                break;
                        }
                        break;
                    case "negotiation_contract_report":
                        switch (biddingType) {
                            case "PRIVATE_QUOTATION": // mua sắm nhỏ lẻ
                                break;
                            case "SHORT_TENDER": // chỉ định thầu rút gọn
                                state = BidPackageStateEnum.VENDOR_SELECTION_RESULT.getCode();
                                applicationEventPublisher.publishEvent(
                                        new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
                                );
                                break;
                            case "DOMESTIC_OPEN_BIDDING": // thấu thầu rộng rãi
                                break;
                            case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER": // Chào hàng cạnh tranh rút gọn
                                break;
                            case "COMPETITIVE_OFFER": // chào hàng cạnh tranh thông thường
                            default:
                                break;
                        }
                        break;
                    case "bidding_report":
                        switch (biddingType) {
                            case "PRIVATE_QUOTATION": // mua sắm nhỏ lẻ
                                break;
                            case "SHORT_TENDER": // chỉ định thầu rút gọn
                                state = BidPackageStateEnum.CONTRACT.getCode();
                                applicationEventPublisher.publishEvent(
                                        new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
                                );
                                break;
                            case "DOMESTIC_OPEN_BIDDING": // thấu thầu rộng rãi
                                break;
                            case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER": // Chào hàng cạnh tranh rút gọn
                                break;
                            case "COMPETITIVE_OFFER": // chào hàng cạnh tranh thông thường
                            default:
                                break;
                        }
                        break;
                    case "bidding_document":
                        switch (biddingType) {
                            case "PRIVATE_QUOTATION": // mua sắm nhỏ lẻ
                                break;
                            case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER": // Chào hàng cạnh tranh rút gọn
                                break;
                            case "SHORT_TENDER": // chỉ định thầu rút gọn
                                state = BidPackageStateEnum.CONTRACT.getCode();
                                applicationEventPublisher.publishEvent(
                                        new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
                                );
                                break;
                            case "DOMESTIC_OPEN_BIDDING": // thấu thầu rộng rãi
                                break;
                            case "COMPETITIVE_OFFER": // chào hàng cạnh tranh thông thường
//                                state = BidPackageStateEnum.RFP_DOCUMENT_APPRAISAL.getCode();
//                                applicationEventPublisher.publishEvent(
//                                        new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
//                                );
                                break;
                            default:
                                break;
                        }
                        break;
                    case "supplier_selection_result":
                        switch (biddingType) {
                            case "PRIVATE_QUOTATION": // mua sắm nhỏ lẻ
                                break;
                            case "SHORT_TENDER": // chỉ định thầu rút gọn
                                break;
                            case "DOMESTIC_OPEN_BIDDING": // thấu thầu rộng rãi
                                break;
                            case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER": // Chào hàng cạnh tranh rút gọn
                                state = BidPackageStateEnum.VENDOR_SELECTED.getCode();
                                applicationEventPublisher.publishEvent(
                                        new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
                                );
                                break;
                            case "COMPETITIVE_OFFER": // chào hàng cạnh tranh thông thường
                                break;
                            default:
                                break;
                        }
                    case "contract":
                        switch (biddingType) {
                            case "PRIVATE_QUOTATION": // mua sắm nhỏ lẻ
                                break;
                            case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER": // Chào hàng cạnh tranh rút gọn
                                break;
                            case "SHORT_TENDER": // chỉ định thầu rút gọn
                                state = BidPackageStateEnum.PURCHASE_ORDER.getCode();
                                applicationEventPublisher.publishEvent(
                                        new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
                                );
                                break;
                            case "DOMESTIC_OPEN_BIDDING": // thấu thầu rộng rãi
                                break;
                            case "COMPETITIVE_OFFER": // chào hàng cạnh tranh thông thường
                            default:
                                break;
                        }
                    case "purchase_order":
                        switch (biddingType) {
                            case "PRIVATE_QUOTATION": // mua sắm nhỏ lẻ
                                break;
                            case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER": // Chào hàng cạnh tranh rút gọn
                                break;
                            case "SHORT_TENDER": // chỉ định thầu rút gọn
//                                state = BidPackageStateEnum.PURCHASE_ORDER.getCode();
//                                applicationEventPublisher.publishEvent(
//                                        new AsyncBidPackageEvent(this, state, companyId, packageCodeId, packageCode, tableName)
//                                );
                                break;
                            case "DOMESTIC_OPEN_BIDDING": // thấu thầu rộng rãi
                                break;
                            case "COMPETITIVE_OFFER": // chào hàng cạnh tranh thông thường
                            default:
                                break;
                        }
                        break;
                    default:
                        break;
                }
            }
        } catch (Exception e) {
            log.error("Error in onPostUpdate: ", e);
        } finally {
            previousStates.get().remove(entity);
        }
    }

    /**
     * Lấy biddingType với Redisson cache mechanism - support cả packageCodeId và packageCode
     */
    private String getBiddingTypeWithCache(String packageCodeId, String packageCode) {
        // Ưu tiên packageCodeId trước (vì query by ID nhanh hơn)
        if (packageCodeId != null && !packageCodeId.trim().isEmpty()) {
            return getBiddingTypeByIdWithCache(packageCodeId);
        }

        // Fallback sang packageCode nếu không có packageCodeId
        if (packageCode != null && !packageCode.trim().isEmpty()) {
            return getBiddingTypeByCodeWithCache(packageCode);
        }

        return null;
    }

    /**
     * Lấy biddingType bằng ID với Redisson cache
     */
    private String getBiddingTypeByIdWithCache(String packageCodeId) {
        if (packageCodeId == null || packageCodeId.trim().isEmpty()) {
            return null;
        }

        String cacheKey = CACHE_KEY_ID_PREFIX + packageCodeId;
        return getBiddingTypeFromRedissonOrDb(cacheKey, () -> queryBiddingTypeById(packageCodeId));
    }

    /**
     * Lấy biddingType bằng Code với Redisson cache
     */
    private String getBiddingTypeByCodeWithCache(String packageCode) {
        if (packageCode == null || packageCode.trim().isEmpty()) {
            return null;
        }

        String cacheKey = CACHE_KEY_CODE_PREFIX + packageCode;
        return getBiddingTypeFromRedissonOrDb(cacheKey, () -> queryBiddingTypeByCode(packageCode));
    }

    /**
     * Generic method để handle Redisson cache logic
     */
    private String getBiddingTypeFromRedissonOrDb(String cacheKey, Supplier<String> dbQuery) {
        try {
            // 1. Thử Redisson cache trước (nếu có)
            if (redissonClient != null) {
                RMapCache<String, String> cache = redissonClient.getMapCache(CACHE_NAME);
                String cachedValue = cache.get(cacheKey);

                if (cachedValue != null) {
                    log.debug("Cache hit for key: " + cacheKey);
                    return cachedValue;
                }

                log.debug("Cache miss for key: " + cacheKey);
            }

            // 2. Cache miss, query database
            String biddingType = dbQuery.get();

            // 3. Lưu vào Redisson cache nếu có kết quả và Redisson available
            if (biddingType != null && redissonClient != null) {
                try {
                    RMapCache<String, String> cache = redissonClient.getMapCache(CACHE_NAME);
                    cache.put(cacheKey, biddingType, 1, TimeUnit.DAYS);
                    log.debug("Cached value for key: " + cacheKey + ", value: " + biddingType);
                } catch (Exception e) {
                    log.warn("Failed to cache value for key: " + cacheKey, e);
                }
            }

            return biddingType;

        } catch (Exception e) {
            log.error("Error in Redisson cache operation for key: " + cacheKey, e);
            // Fallback: query database directly
            return dbQuery.get();
        }
    }

    /**
     * Invalidate cache cho một package cụ thể (có thể dùng khi update package)
     */
    public void invalidateCache(String packageCodeId, String packageCode) {
        if (redissonClient == null) {
            return;
        }

        try {
            RMapCache<String, String> cache = redissonClient.getMapCache(CACHE_NAME);

            if (packageCodeId != null && !packageCodeId.trim().isEmpty()) {
                String cacheKeyId = CACHE_KEY_ID_PREFIX + packageCodeId;
                cache.remove(cacheKeyId);
                log.debug("Invalidated cache for key: " + cacheKeyId);
            }

            if (packageCode != null && !packageCode.trim().isEmpty()) {
                String cacheKeyCode = CACHE_KEY_CODE_PREFIX + packageCode;
                cache.remove(cacheKeyCode);
                log.debug("Invalidated cache for key: " + cacheKeyCode);
            }
        } catch (Exception e) {
            log.error("Error invalidating cache", e);
        }
    }

    /**
     * Clear all bidding type cache (có thể dùng cho admin operations)
     */
    public void clearAllBiddingTypeCache() {
        if (redissonClient == null) {
            return;
        }

        try {
            RMapCache<String, String> cache = redissonClient.getMapCache(CACHE_NAME);
            cache.clear();
            log.info("Cleared all bidding type cache");
        } catch (Exception e) {
            log.error("Error clearing all bidding type cache", e);
        }
    }

    /**
     * Get cache statistics (useful for monitoring)
     */
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();
        if (redissonClient == null) {
            stats.put("status", "Redis not available");
            return stats;
        }

        try {
            RMapCache<String, String> cache = redissonClient.getMapCache(CACHE_NAME);
            stats.put("cacheSize", cache.size());
            stats.put("cacheName", CACHE_NAME);
            stats.put("expireDays", 1);
            stats.put("status", "Active");
        } catch (Exception e) {
            stats.put("status", "Error: " + e.getMessage());
        }

        return stats;
    }

    /**
     * Query biddingType từ database bằng ID
     */
    private String queryBiddingTypeById(String packageCodeId) {
        try {
            if (jdbcTemplate == null) {
                log.warn("JdbcTemplate is null, cannot query biddingType");
                return null;
            }

            String sql = String.format("SELECT bidding_type FROM %s.bidding_package WHERE id = ?", databaseSchema);
            String result = jdbcTemplate.queryForObject(sql, String.class, packageCodeId);
            log.debug("Queried biddingType by ID: " + packageCodeId + ", result: " + result);
            return result;
        } catch (Exception e) {
            log.error("Error querying biddingType by ID for packageCodeId: " + packageCodeId, e);
            return null;
        }
    }

    /**
     * Query biddingType từ database bằng Package Code
     */
    private String queryBiddingTypeByCode(String packageCode) {
        try {
            if (jdbcTemplate == null) {
                log.warn("JdbcTemplate is null, cannot query biddingType");
                return null;
            }

            String sql = String.format("SELECT bidding_type FROM %s.bidding_package WHERE code = ?", databaseSchema);
            String result = jdbcTemplate.queryForObject(sql, String.class, packageCode);
            log.debug("Queried biddingType by Code: " + packageCode + ", result: " + result);
            return result;
        } catch (Exception e) {
            log.error("Error querying biddingType by Code for packageCode: " + packageCode, e);
            return null;
        }
    }

    // Các method helper
    private Object getFieldValue(Object entity, String fieldName) {
        try {
            Field field = entity.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(entity);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            try {
                String getterName = "get" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
                Method getter = entity.getClass().getMethod(getterName);
                return getter.invoke(entity);
            } catch (Exception ex) {
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    private String getTableName(Object entity) {
        Class<?> entityClass = entity.getClass();
        if (entityClass.isAnnotationPresent(Table.class)) {
            Table tableAnnotation = entityClass.getAnnotation(Table.class);
            if (!tableAnnotation.name().isEmpty()) {
                return tableAnnotation.name();
            }
        }
        return entityClass.getSimpleName().toLowerCase();
    }

    private String determineFieldToTrack(String tableName) {
        switch (tableName.toLowerCase()) {
            case "purchase_order":
                return "poState";
            case "aprraisal_vendor_selection_plan":
                return "avspState";
            case "vendor_selection_plan":
                return "vspState";
            case "negotiation_contract_report":
                return "biddingState";
            default:
                return "state";
        }
    }

    private String safeToString(Object value) {
        try {
            if (value == null) {
                return null;
            }
            return value.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private Long safeToLong(Object value) {
        try {
            if (value == null) {
                return null;
            }
            if (value instanceof Long) {
                return (Long) value;
            }
            if (value instanceof Integer) {
                return ((Integer) value).longValue();
            }
            if (value instanceof String) {
                String strValue = (String) value;
                if (strValue.trim().isEmpty()) {
                    return null;
                }
                return Long.parseLong(strValue.trim());
            }
            if (value instanceof Number) {
                return ((Number) value).longValue();
            }
            String strValue = value.toString().trim();
            if (strValue.isEmpty()) {
                return null;
            }
            return Long.parseLong(strValue);
        } catch (Exception e) {
            return null;
        }
    }

    private Object getPreviousValueFromDatabase(String tableName, String fieldToTrack, Object entityId) {
        try {
            if (jdbcTemplate == null) {
                log.warn("JdbcTemplate is null, cannot query previous value");
                return null;
            }

            // Chuyển đổi field name từ camelCase sang snake_case nếu cần
            String columnName = convertToSnakeCase(fieldToTrack);

            String sql = String.format("SELECT %s FROM %s.%s WHERE id = ?",
                    columnName, databaseSchema, tableName);

            try {
                Object result = jdbcTemplate.queryForObject(sql, Object.class, entityId);
                log.debug("Queried previous value for table: " + tableName +
                        ", field: " + fieldToTrack + ", id: " + entityId +
                        ", result: " + result);
                return result;
            } catch (org.springframework.dao.EmptyResultDataAccessException e) {
                log.warn("No record found for table: " + tableName + ", id: " + entityId);
                return null;
            }

        } catch (Exception e) {
            log.error("Error querying previous value from database for table: " + tableName +
                    ", field: " + fieldToTrack + ", id: " + entityId, e);
            return null;
        }
    }


    private String convertToSnakeCase(String camelCase) {
        if (camelCase == null || camelCase.isEmpty()) {
            return camelCase;
        }

        StringBuilder result = new StringBuilder();
        result.append(Character.toLowerCase(camelCase.charAt(0)));

        for (int i = 1; i < camelCase.length(); i++) {
            char c = camelCase.charAt(i);
            if (Character.isUpperCase(c)) {
                result.append('_').append(Character.toLowerCase(c));
            } else {
                result.append(c);
            }
        }

        return result.toString();
    }
}