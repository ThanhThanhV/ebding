package com.xdp.service;

import com.xdp.dto.UnitDto;
import com.xdp.md.sdk.dto.UnitInfo;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UnitNamesTest {

    static UnitInfo shared(Long id, String code, String name) {
        UnitInfo unit = new UnitInfo();
        unit.setId(id);
        unit.setCode(code);
        unit.setName(name);
        return unit;
    }

    @Test
    void tenVaMaDvtTheoIdMdDungChungCuaHangHoa() {
        UnitNames names = UnitNames.of(List.of(), List.of(shared(604937423863552L, "KG", "kg")));

        assertEquals("kg", names.nameOf("604937423863552"));
        assertEquals("KG", names.codeOf("604937423863552"));
    }

    @Test
    void duLieuCuTheoDanhMucDvtEbiddingVanCoTen() {
        UnitDto legacy = UnitDto.builder().id("783563f3-bad2-4bae").unitCode("CAI").unitName("Cái").build();

        UnitNames names = UnitNames.of(List.of(legacy), List.of(shared(1L, "TAN", "Tấn")));

        assertEquals("Cái", names.nameOf("783563f3-bad2-4bae"));
        assertEquals("CAI", names.codeOf("783563f3-bad2-4bae"));
        assertEquals("Tấn", names.nameOf("1"));
    }

    @Test
    void idKhongCoTrongDanhMucHoacNullThiTrongKhongLoi() {
        // Trước đây Ngân hàng giá gọi getUnitName() trên null → NPE; các bản in khác để trống ĐVT
        UnitNames names = UnitNames.of(List.of(), List.of());

        assertEquals("", names.nameOf("604937423863552"));
        assertEquals("", names.codeOf("604937423863552"));
        assertEquals("", names.nameOf(null));
        assertEquals("", names.codeOf(null));
    }

    @Test
    void boQuaPhanTuNullThieuIdThieuTenVaDanhSachNull() {
        List<UnitInfo> shared = new ArrayList<>();
        shared.add(null);
        shared.add(shared(5L, null, null));
        List<UnitDto> legacy = new ArrayList<>();
        legacy.add(null);
        legacy.add(UnitDto.builder().id(null).unitName("X").build());

        UnitNames names = UnitNames.of(legacy, shared);
        assertEquals("", names.nameOf("5"));
        assertEquals("", names.codeOf("5"));
        assertEquals("", UnitNames.of(null, null).nameOf("5"));
    }
}
