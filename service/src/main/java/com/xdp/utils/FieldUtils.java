package com.xdp.utils;

import java.util.List;

public class FieldUtils {
    public static final String ITEM_CODE = "item-code";
    public static final String ITEM_NAME = "item-name";
    public static final String ITEM_SPEC = "item-spec";
    public static final String ITEM_UNIT = "item-unit";
    public static final String UNIT_ID = "unit-id";
    public static final String EXPLAIN = "explain";
    public static final String ITEM_QUANTITY = "item-quantity";
    public static final String ITEM_PRICE = "item-price";
    public static final String ITEM_TOTAL = "item-total";
    public static final String BUDGET = "budget";
    public static final String BUDGET_CODE = "budget-code";
    public static final String BUDGET_NAME = "budget-name";
    public static final String CURRENCY = "item-currency";
    public static final String CURRENCY_CODE = "currency-code";
    public static final String CURRENCY_NAME = "currency-name";
    public static final String OPTIONAL_BUDGET = "budget";
    public static final String DATA_EMPLOYEE = "employee";
    public static final String DATA_ORG = "org";
    public static final String DATA_CREATED_AT = "created-at";

    public static final List<String> ARRAY = List.of(ITEM_CODE, ITEM_NAME, ITEM_SPEC, ITEM_UNIT, UNIT_ID,
            DATA_EMPLOYEE, DATA_ORG, DATA_CREATED_AT);
    public static final List<Integer> ARRAY_WIDTH = List.of(30 * 256, 40 * 256, 40 * 256, 20 * 256, 20 * 256, 20 * 256,
            20 * 256, 20 * 256);
    public static final List<String> ARRAY_BUDGET = List.of(BUDGET, BUDGET_CODE, BUDGET_NAME);
    public static final List<Integer> ARRAY_BUDGET_WIDTH = List.of(25 * 256, 20 * 256, 20 * 256);
    public static final List<String> ARRAY_CURRENCY = List.of(CURRENCY, CURRENCY_CODE, CURRENCY_NAME);
    public static final List<Integer> ARRAY_CURRENCY_WIDTH = List.of(25 * 256, 20 * 256, 20 * 256);
}
