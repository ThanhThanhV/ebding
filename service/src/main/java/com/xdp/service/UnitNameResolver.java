package com.xdp.service;

import com.xdp.lib.utils.Constants;
import com.xdp.md.sdk.dto.UnitInfo;
import com.xdp.md.sdk.shared.UnitSharedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Nạp bảng tra ĐVT của một công ty: danh mục ĐVT dùng chung md (nguồn của {@code unitId} hàng hóa)
 * và danh mục ĐVT riêng ebidding-md (dữ liệu cũ). Một nguồn lỗi thì bỏ nguồn đó, không chặn bản in.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UnitNameResolver {

    private final MdService mdService;
    private final UnitSharedService unitSharedService;

    public UnitNames forCompany(Long companyId) {
        return UnitNames.of(mdService.listUnit(companyId), sharedUnits(companyId));
    }

    private List<UnitInfo> sharedUnits(Long companyId) {
        try {
            return unitSharedService.getAllUnitInfoByCompany(companyId, null, Constants.ENTITY_ACTIVE);
        } catch (RuntimeException e) {
            log.warn("Không lấy được danh mục ĐVT md, cid={}: {}", companyId, e.getMessage());
            return List.of();
        }
    }
}
