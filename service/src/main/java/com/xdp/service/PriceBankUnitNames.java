package com.xdp.service;

import com.xdp.dto.UnitDto;
import com.xdp.md.sdk.dto.UnitInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tra tên đơn vị tính cho báo cáo Ngân hàng giá theo {@code unitId} của hàng hóa.
 *
 * <p>Hàng hóa dịch vụ lưu {@code unitId} theo danh mục ĐVT dùng chung của md (id số, qua md-sdk),
 * còn dữ liệu cũ có thể trỏ danh mục ĐVT riêng của ebidding-md (id chuỗi). Gộp cả hai nguồn;
 * id không tìm thấy trả chuỗi rỗng thay vì lỗi.
 */
final class PriceBankUnitNames {

    private final Map<String, String> names;

    private PriceBankUnitNames(Map<String, String> names) {
        this.names = names;
    }

    static PriceBankUnitNames of(List<UnitDto> ebiddingUnits, List<UnitInfo> sharedUnits) {
        Map<String, String> names = new HashMap<>();
        if (ebiddingUnits != null) {
            for (UnitDto unit : ebiddingUnits) {
                if (unit != null && unit.getId() != null && unit.getUnitName() != null) {
                    names.putIfAbsent(unit.getId(), unit.getUnitName());
                }
            }
        }
        if (sharedUnits != null) {
            for (UnitInfo unit : sharedUnits) {
                if (unit != null && unit.getId() != null && unit.getName() != null) {
                    names.put(String.valueOf(unit.getId()), unit.getName());
                }
            }
        }
        return new PriceBankUnitNames(names);
    }

    String nameOf(String unitId) {
        if (unitId == null) {
            return "";
        }
        return names.getOrDefault(unitId, "");
    }
}
