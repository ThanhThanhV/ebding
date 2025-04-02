package com.xdp.utils.excel_helper;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

public class ImportExcelUtils {

    public static void validateFieldsNulls(Object obj, List<String> fieldErrors, List<String> errorMessages, Map<String, String> keyErrorMess) {
        for (Map.Entry<String, String> entry : keyErrorMess.entrySet()) {
            try {
                Field field = obj.getClass().getDeclaredField(entry.getKey());
                field.setAccessible(true);
                Object value = field.get(obj);

                if (value == null || (value instanceof String && ((String) value).trim().isEmpty())) {
                    fieldErrors.add(entry.getKey());
                    errorMessages.add(entry.getValue());
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new IllegalArgumentException("error-while-fetching");
            }
        }
    }

    public static void validateFieldsError(Object obj, List<String> fieldErrors, List<String> errorMessages,
                                           Map<String, String> mapErrorMess, Map<String, Object> mapCodeId) {
        for (Map.Entry<String, String> entry : mapErrorMess.entrySet()) {
            try {
                Field field = obj.getClass().getDeclaredField(entry.getKey());
                field.setAccessible(true);
                Object value = field.get(obj);

                Map<String, Object> mapCode = (Map) mapCodeId.get(entry.getKey());

                if(mapCode !=null && !mapCode.containsKey(value)) {
                    addFieldAndMessageError(entry.getKey(), mapErrorMess.get(entry.getKey()), fieldErrors, errorMessages);
                }

            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new IllegalArgumentException("error-while-fetching");
            }
        }
    }

    public static void addFieldAndMessageError(String errorCode, String errorMessage, List<String> fieldErrors, List<String> errorMessages ) {
        if (!fieldErrors.contains(errorCode)) {
            fieldErrors.add(errorCode);
            errorMessages.add(errorMessage);
        }
    }
}
