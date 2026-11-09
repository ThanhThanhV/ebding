package com.xdp.service;

import com.xdp.dto.UnitDto;
import com.xdp.md.sdk.dto.UnitInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tra tên / mã đơn vị tính theo {@code unitId} của hàng hóa cho các bản in, báo cáo.
 *
 * <p>Hàng hóa dịch vụ lưu {@code unitId} theo danh mục ĐVT dùng chung của md (id số, qua md-sdk),
 * còn dữ liệu cũ có thể trỏ danh mục ĐVT riêng của ebidding-md (id chuỗi). Gộp cả hai nguồn;
 * id không tìm thấy trả chuỗi rỗng thay vì lỗi. Lấy theo công ty qua {@link UnitNameResolver}.
 */
public final class UnitNames {

    private record Unit(String code, String name) {
    }

    private final Map<String, Unit> units;

    private UnitNames(Map<String, Unit> units) {
        this.units = units;
    }

    static UnitNames of(List<UnitDto> ebiddingUnits, List<UnitInfo> sharedUnits) {
        Map<String, Unit> units = new HashMap<>();
        if (ebiddingUnits != null) {
            for (UnitDto unit : ebiddingUnits) {
                if (unit != null && unit.getId() != null) {
                    units.putIfAbsent(unit.getId(), new Unit(unit.getUnitCode(), unit.getUnitName()));
                }
            }
        }
        if (sharedUnits != null) {
            for (UnitInfo unit : sharedUnits) {
                if (unit != null && unit.getId() != null) {
                    units.put(String.valueOf(unit.getId()), new Unit(unit.getCode(), unit.getName()));
                }
            }
        }
        return new UnitNames(units);
    }

    /** Tên ĐVT; không có thì chuỗi rỗng. */
    public String nameOf(String unitId) {
        Unit unit = unitId == null ? null : units.get(unitId);
        return unit == null || unit.name() == null ? "" : unit.name();
    }

    /** Mã ĐVT; không có thì chuỗi rỗng. */
    public String codeOf(String unitId) {
        Unit unit = unitId == null ? null : units.get(unitId);
        return unit == null || unit.code() == null ? "" : unit.code();
    }
}
