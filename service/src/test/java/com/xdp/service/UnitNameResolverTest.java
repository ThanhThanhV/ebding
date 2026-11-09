package com.xdp.service;

import com.xdp.dto.UnitDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.md.sdk.shared.UnitSharedService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UnitNameResolverTest {

    private static final Long CID = 683480429497600L;

    @Mock
    private MdService mdService;
    @Mock
    private UnitSharedService unitSharedService;
    @InjectMocks
    private UnitNameResolver resolver;

    @Test
    void gopDvtMdDungChungVaDanhMucEbiddingCu() {
        when(mdService.listUnit(CID)).thenReturn(List.of(UnitDto.builder().id("legacy-1").unitCode("CAI").unitName("Cái").build()));
        when(unitSharedService.getAllUnitInfoByCompany(eq(CID), isNull(), eq(Constants.ENTITY_ACTIVE)))
                .thenReturn(List.of(UnitNamesTest.shared(604939378659072L, "TAN", "Tấn")));

        UnitNames names = resolver.forCompany(CID);

        assertEquals("Tấn", names.nameOf("604939378659072"));
        assertEquals("TAN", names.codeOf("604939378659072"));
        assertEquals("Cái", names.nameOf("legacy-1"));
    }

    @Test
    void mdLoiThiVanTraBangTraTuDanhMucCuKhongNemLoi() {
        when(mdService.listUnit(CID)).thenReturn(List.of(UnitDto.builder().id("legacy-1").unitName("Cái").build()));
        when(unitSharedService.getAllUnitInfoByCompany(anyLong(), any(), any())).thenThrow(new BusinessException("md down"));

        UnitNames names = resolver.forCompany(CID);

        assertEquals("Cái", names.nameOf("legacy-1"));
        assertEquals("", names.nameOf("604939378659072"));
    }
}
