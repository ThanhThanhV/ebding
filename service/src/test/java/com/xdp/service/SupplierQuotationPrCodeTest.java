package com.xdp.service;

import com.xdp.model.BiddingPackageItem;
import com.xdp.model.SupplierQuotationItem;
import com.xdp.repository.BiddingPackageItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

/** Dòng báo giá NCC tự lấy mã YCMS (prCode) theo hàng gói — Tạo PO đọc làm cột "Đơn hàng". */
@ExtendWith(MockitoExtension.class)
class SupplierQuotationPrCodeTest {

    @Mock BiddingPackageItemRepository biddingPackageItemRepository;
    @InjectMocks SupplierQuotationService service;

    private static BiddingPackageItem pkg(String id, Long refId, String code, String division, String prNumber) {
        BiddingPackageItem i = new BiddingPackageItem();
        i.setId(id);
        i.setRefId(refId);
        i.setMaterialCode(code);
        i.setDivisionRefNo(division);
        i.setPrNumber(prNumber);
        return i;
    }

    private static SupplierQuotationItem row(Long biddingItemId, String code, String prCode) {
        SupplierQuotationItem r = new SupplierQuotationItem();
        r.setBiddingItemId(biddingItemId);
        r.setItemCode(code);
        r.setPrCode(prCode);
        return r;
    }

    private void fill(List<SupplierQuotationItem> rows) {
        service.fillPrCodes(7L, "GT-1", rows, SupplierQuotationItem::getPrCode, SupplierQuotationItem::setPrCode,
                SupplierQuotationItem::getBiddingItemId, SupplierQuotationItem::getItemCode);
    }

    @Test
    void fillsByRefIdThenCodeAndKeepsExisting() {
        when(biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus(eq(7L), eq("GT-1"), anyInt()))
                .thenReturn(List.of(
                        pkg("u1", 101L, "VT_A", "PR-2026-074", null),
                        pkg("u2", 102L, "VT_B", "PR-1, PR-2", null),     // gói gộp nhiều YCMS → mã đầu
                        pkg("u3", null, "VT_C", null, "PR-2026-099")));   // không có divisionRefNo → prNumber
        SupplierQuotationItem byRef = row(101L, null, null);
        SupplierQuotationItem merged = row(102L, "VT_B", null);
        SupplierQuotationItem byCode = row(null, " vt_c ", null);
        SupplierQuotationItem kept = row(101L, "VT_A", "PR-GIU");
        SupplierQuotationItem none = row(null, "VT_X", null);

        fill(List.of(byRef, merged, byCode, kept, none));

        assertEquals("PR-2026-074", byRef.getPrCode());
        assertEquals("PR-1", merged.getPrCode());
        assertEquals("PR-2026-099", byCode.getPrCode());
        assertEquals("PR-GIU", kept.getPrCode());
        assertNull(none.getPrCode());
    }

    @Test
    void skipsLookupWhenAllRowsHavePrCode() {
        fill(List.of(row(101L, "VT_A", "PR-1")));
        verifyNoInteractions(biddingPackageItemRepository);
    }
}
