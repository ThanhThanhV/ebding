package com.xdp.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.lib.exceptions.BusinessException;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.util.Map;

public class XCommonUtils {

    static Logger LOGGER = LoggerFactory.getLogger(XCommonUtils.class);

    public static String buildSQLQuery(String schema, String tableName) {
        if (ObjectUtils.isEmpty(schema) || ObjectUtils.isEmpty(tableName)) {
            throw new BusinessException(AppConstants.ValidationCode.request_required);
        }

        return "WITH RECURSIVE CategoryTree AS ( " +
               "    SELECT x.id, " +
               "           x.company_id, " +
               "           x.code, " +
               "           x.name, " +
               "           NULL::text       AS parent_code, " +
               "           NULL::text       AS parent_name_x, " +
               "           x.create_date, " +
               "           x.modified_date, " +
               "           x.status, " +
               "           x.update_by, " +
               "           x.create_by, " +
               "           1                AS level " +
               "    FROM " + schema + "." + tableName + " x " +
               "    WHERE x.company_id = :cid " +
               "      AND (LOWER(CONCAT(COALESCE(x.code, ''), COALESCE(x.name, ''))) LIKE :keyword OR :keyword = '#') " +
               "      AND (x.status = :status OR :status = -1) " +
               "      AND (x.id = (:id) OR '-1' = (:id)) " +
               "    UNION ALL " +
               "    SELECT xx.id, " +
               "           xx.company_id, " +
               "           xx.code, " +
               "           xx.name, " +
               "           ct.code          AS parent_code, " +
               "           ct.name          AS parent_name_x, " +
               "           xx.create_date, " +
               "           xx.modified_date, " +
               "           xx.status, " +
               "           xx.update_by, " +
               "           xx.create_by, " +
               "           ct.level + 1 " +
               "    FROM " + schema + "." + tableName + " xx " +
               "             INNER JOIN CategoryTree ct ON ct.code = xx.parent_code " +
               "    WHERE ct.level < 10 " +
               ") " +
               "SELECT DISTINCT ON (ct.code) ct.*, " +
               "       CASE WHEN ct.parent_code IS NOT NULL THEN CONCAT(ct.parent_code, ' - ', ct.parent_name_x) ELSE NULL END AS parent_name " +
               "FROM CategoryTree ct " +
               "ORDER BY ct.code, ct.level DESC ";
    }

    public static String getErrorMessage(String message) {
        String errorMessage = message;

        int startIndex = message.indexOf("{");
        int endIndex = message.lastIndexOf("}") + 1;

        if (startIndex != -1) {
            String jsonString = message.substring(startIndex, endIndex);

            try {
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(jsonString);
                errorMessage = jsonNode.get("message").asText();
            } catch (Exception ex) {
                LOGGER.error("---> Error parsing JSON message: {}", ex.getMessage());
            }
        } else {
            LOGGER.error("Không tìm thấy phần JSON trong chuỗi.");
        }

        return errorMessage;
    }

    public static Mono<BusinessException> handleError(String errorBody) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> errorMap = objectMapper.readValue(errorBody, new TypeReference<>() {
            });
            String message = (String) errorMap.getOrDefault("message", "---> ZimJi ---> Unknown error");
            return Mono.error(new BusinessException("1997", message));
        } catch (Exception e) {
            return Mono.error(new BusinessException("Unknown error"));
        }
    }

}
