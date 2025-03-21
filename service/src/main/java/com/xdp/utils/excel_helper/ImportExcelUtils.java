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

//    public static void validateFieldsError(Object obj, List<String> fieldErrors, List<String> errorMessages,
//                                           Map<String, String> keyErrorMess, Map<String, Object> ) {
//        for (Map.Entry<String, String> entry : keyErrorMess.entrySet()) {
//            try {
//                Field field = obj.getClass().getDeclaredField(entry.getKey());
//                field.setAccessible(true);
//                Object value = field.get(obj);
//
//                if(!priceSource.contains(o.getPriceSource())) {
//                    addFieldAndMessageError("priceSource", "Nguồn giá không hợp lệ.", fieldErrors, errorMessages);
//                }
//
//                if (value == null || (value instanceof String && ((String) value).trim().isEmpty())) {
//                    fieldErrors.add(entry.getKey());
//                    errorMessages.add(entry.getValue());
//                }
//            } catch (NoSuchFieldException | IllegalAccessException e) {
//                throw new IllegalArgumentException("error-while-fetching");
//            }
//        }
//    }

    public static void addFieldAndMessageError(String errorCode, String errorMessage, List<String> fieldErrors, List<String> errorMessages ) {
        errorMessages.add(errorMessage);
        if (!fieldErrors.contains(errorCode)) {
            fieldErrors.add(errorCode);
        }
    }

    public static void addFieldError(String errorCode, List<String> fieldErrors) {
        if (!fieldErrors.contains(errorCode)) {
            fieldErrors.add(errorCode);
        }
    }
}
