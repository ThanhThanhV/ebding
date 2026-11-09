package com.xdp.service;

import com.xdp.dto.UnitDto;
import com.xdp.md.sdk.dto.UnitInfo;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PriceBankUnitNamesTest {

    private static UnitInfo shared(Long id, String name) {
        UnitInfo unit = new UnitInfo();
        unit.setId(id);
        unit.setName(name);
        return unit;
    }

    @Test
    void tenDvtTheoIdMdDungChungCuaHangHoa() {
        PriceBankUnitNames names = PriceBankUnitNames.of(List.of(), List.of(shared(604937423863552L, "kg")));

        assertEquals("kg", names.nameOf("604937423863552"));
    }

    @Test
    void duLieuCuTheoDanhMucDvtEbiddingVanCoTen() {
        UnitDto legacy = UnitDto.builder().id("783563f3-bad2-4bae").unitName("Cái").build();

        PriceBankUnitNames names = PriceBankUnitNames.of(List.of(legacy), List.of(shared(1L, "Tấn")));

        assertEquals("Cái", names.nameOf("783563f3-bad2-4bae"));
        assertEquals("Tấn", names.nameOf("1"));
    }

    @Test
    void idKhongCoTrongDanhMucHoacNullThiTrongKhongLoi() {
        // Trước đây unitMap.get(...) trả null rồi gọi getUnitName() → NullPointerException, xuất Excel trả 400
        PriceBankUnitNames names = PriceBankUnitNames.of(List.of(), List.of());

        assertEquals("", names.nameOf("604937423863552"));
        assertEquals("", names.nameOf(null));
    }

    @Test
    void boQuaPhanTuNullHoacThieuTenVaDanhSachNull() {
        List<UnitInfo> shared = new ArrayList<>();
        shared.add(null);
        shared.add(shared(5L, null));
        List<UnitDto> legacy = new ArrayList<>();
        legacy.add(null);
        legacy.add(UnitDto.builder().id(null).unitName("X").build());

        assertEquals("", PriceBankUnitNames.of(legacy, shared).nameOf("5"));
        assertEquals("", PriceBankUnitNames.of(null, null).nameOf("5"));
    }
}
