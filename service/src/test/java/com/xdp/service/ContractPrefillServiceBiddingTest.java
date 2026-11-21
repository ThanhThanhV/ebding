package com.xdp.service;

import com.xdp.dto.BiddingEvaluationDto;
import com.xdp.dto.BiddingEvaluationItemDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.BiddingPackage;
import com.xdp.model.BiddingPackageItem;
import com.xdp.model.BiddingReport;
import com.xdp.model.NegotiationContractReport;
import com.xdp.repository.*;
import com.xdp.utils.constant.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Nguồn prefill "bidding": nút Tạo hợp đồng ở Báo cáo thẩm định KQLCNT. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ContractPrefillServiceBiddingTest {

    private static final Long CID = 7L;
    private static final String PKG = "GT-2026-0187";

    @Mock BiddingPackageRepository biddingPackageRepository;
    @Mock SupplierQuotationRepository supplierQuotationRepository;
    @Mock SupplierQuotationItemRepository supplierQuotationItemRepository;
    @Mock CompetitiveEvaluationRepository competitiveEvaluationRepository;
    @Mock CompetitiveEvaluationSelectionRepository selectionRepository;
    @Mock CompetitiveQuotationRepository competitiveQuotationRepository;
    @Mock CompetitiveQuotationItemRepository competitiveQuotationItemRepository;
    @Mock NegotiationContractReportRepository negotiationContractReportRepository;
    @Mock BiddingPackageItemRepository biddingPackageItemRepository;
    @Mock BiddingEvaluationService biddingEvaluationService;
    @Mock BiddingReportRepository biddingReportRepository;

    @InjectMocks ContractPrefillService service;

    @BeforeEach
    void setUp() {
        BiddingPackage pkg = new BiddingPackage();
        pkg.setCode(PKG);
        pkg.setName("Các hạng mục trường học quý 4/2026");
        pkg.setBiddingType("DOMESTIC_OPEN_BIDDING");
        when(biddingPackageRepository.findByCompanyIdAndCodeAndStatus(CID, PKG, Constants.ENTITY_ACTIVE))
                .thenReturn(Optional.of(pkg));

        BiddingPackageItem i1 = new BiddingPackageItem();
        i1.setId("item-1");
        i1.setMaterialCode("IT_MHMT");
        i1.setMaterialName("Màn hình");
        i1.setUnit("Chiếc");
        i1.setQuantity(new BigDecimal("10"));
        i1.setPricePerUnit(new BigDecimal("1000"));
        BiddingPackageItem i2 = new BiddingPackageItem();
        i2.setId("item-2");
        i2.setMaterialCode("PM00001");
        i2.setQuantity(new BigDecimal("2"));
        i2.setPricePerUnit(new BigDecimal("500"));
        when(biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus(CID, PKG, Constants.ENTITY_ACTIVE))
                .thenReturn(List.of(i1, i2));

        when(supplierQuotationRepository.findMdmVendorIdByCode(eq(CID), anyString())).thenReturn(999L);
    }

    private NegotiationContractReport bbdphd(String vendor, String state, Instant created) {
        NegotiationContractReport r = new NegotiationContractReport();
        r.setType("BBDPHD");
        r.setVendorCode(vendor);
        r.setBiddingState(state);
        r.setStatus(Constants.ENTITY_ACTIVE);
        r.setCreateDate(created);
        return r;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> items(Map<String, Object> out) {
        return (List<Map<String, Object>>) out.get("commodityServices");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> partyB(Map<String, Object> out) {
        return (Map<String, Object>) ((Map<String, Object>) out.get("relatedInvolves")).get("B");
    }

    @Test
    void nhaThauTuBienBanDaDuyetMoiNhat_vaGiaTheoHSDT() {
        when(negotiationContractReportRepository.findByBiddingCodeAndCompanyIdAndType(PKG, CID, "BBDPHD"))
                .thenReturn(List.of(
                        bbdphd("OLD", "APPROVED", Instant.parse("2026-11-01T00:00:00Z")),
                        bbdphd("AMOS", "APPROVED", Instant.parse("2026-11-10T00:00:00Z")),
                        bbdphd("DRAFT_V", "NEW", Instant.parse("2026-11-20T00:00:00Z"))));
        BiddingEvaluationItemDto bid = new BiddingEvaluationItemDto();
        bid.setBiddingPackageItemId("item-1");
        bid.setMaterialPrice(800d);
        BiddingEvaluationDto hsdt = new BiddingEvaluationDto();
        hsdt.setItems(List.of(bid));
        when(biddingEvaluationService.getByPackageCodeAndVendorCode(CID, PKG, "AMOS")).thenReturn(hsdt);

        Map<String, Object> out = service.build(CID, "bidding", PKG, null);

        assertThat(out.get("type")).isEqualTo("purchase_contract");
        assertThat(out.get("biddingPackageCode")).isEqualTo(PKG);
        assertThat(out.get("selectionMethod")).isEqualTo("DOMESTIC_OPEN_BIDDING");
        assertThat(partyB(out)).containsEntry("vendorCode", "AMOS").containsEntry("refId", 999L);
        // item-1: giá HSDT 800 × 10; item-2: không có trong HSDT → giá gói 500 × 2
        assertThat(items(out).get(0)).containsEntry("itemCode", "IT_MHMT")
                .containsEntry("price", BigDecimal.valueOf(800d));
        assertThat((BigDecimal) items(out).get(0).get("totalValue")).isEqualByComparingTo("8000");
        assertThat(items(out).get(1)).containsEntry("price", new BigDecimal("500"));
        assertThat((BigDecimal) items(out).get(1).get("totalValue")).isEqualByComparingTo("1000");
    }

    @Test
    void traBenBTruocKhiDocHSDT_vìDocHSDTChuyenTenant() {
        when(negotiationContractReportRepository.findByBiddingCodeAndCompanyIdAndType(PKG, CID, "BBDPHD"))
                .thenReturn(List.of(bbdphd("AMOS", "APPROVED", Instant.now())));

        service.build(CID, "bidding", PKG, null);

        InOrder order = inOrder(supplierQuotationRepository, biddingEvaluationService);
        order.verify(supplierQuotationRepository).findMdmVendorIdByCode(CID, "AMOS");
        order.verify(biddingEvaluationService).getByPackageCodeAndVendorCode(CID, PKG, "AMOS");
    }

    @Test
    void docHSDTLoi_vanTraVeVoiGiaGoi() {
        when(negotiationContractReportRepository.findByBiddingCodeAndCompanyIdAndType(PKG, CID, "BBDPHD"))
                .thenReturn(List.of(bbdphd("AMOS", "CONFIRM", Instant.now())));
        when(biddingEvaluationService.getByPackageCodeAndVendorCode(any(), any(), any()))
                .thenThrow(new BusinessException("bidding_evaluation_not_found"));

        Map<String, Object> out = service.build(CID, "bidding", PKG, null);

        assertThat(items(out)).hasSize(2);
        assertThat(items(out).get(0)).containsEntry("price", new BigDecimal("1000"));
        assertThat(partyB(out)).containsEntry("vendorCode", "AMOS");
    }

    @Test
    void khongCoBienBan_layNhaThauTuBaoCaoDanhGiaDaDuyetCuaDungCongTy() {
        when(negotiationContractReportRepository.findByBiddingCodeAndCompanyIdAndType(PKG, CID, "BBDPHD"))
                .thenReturn(List.of());
        BiddingReport otherCompany = new BiddingReport();
        otherCompany.setCompanyId(99L);
        otherCompany.setStatus(Constants.ENTITY_ACTIVE);
        otherCompany.setState("APPROVED");
        otherCompany.setCreateDate(Instant.parse("2026-11-20T00:00:00Z"));
        otherCompany.setNegotiateContracts("[{\"negotiationVendorName\":{\"vendorCode\":\"KHAC_CTY\"}}]");
        BiddingReport mine = new BiddingReport();
        mine.setCompanyId(CID);
        mine.setStatus(Constants.ENTITY_ACTIVE);
        mine.setState("APPROVED");
        mine.setCreateDate(Instant.parse("2026-11-10T00:00:00Z"));
        mine.setNegotiateContracts("[{\"partCode\":\"1\",\"negotiationVendorName\":{\"vendorCode\":\"NCC999999\"}}]");
        when(biddingReportRepository.findByBiddingPackageCodeIn(List.of(PKG))).thenReturn(List.of(otherCompany, mine));

        Map<String, Object> out = service.build(CID, "bidding", PKG, null);

        assertThat(partyB(out)).containsEntry("vendorCode", "NCC999999");
    }

    @Test
    void khongTimDuocNhaThau_benBTrong_khongDocHSDT() {
        when(negotiationContractReportRepository.findByBiddingCodeAndCompanyIdAndType(PKG, CID, "BBDPHD"))
                .thenReturn(List.of());
        when(biddingReportRepository.findByBiddingPackageCodeIn(any())).thenReturn(List.of());

        Map<String, Object> out = service.build(CID, "bidding", PKG, null);

        assertThat(partyB(out).get("vendorCode")).isNull();
        assertThat(partyB(out).get("refId")).isNull();
        assertThat(items(out)).hasSize(2);
        verifyNoInteractions(biddingEvaluationService);
    }

    @Test
    void vendorIdTuFE_uuTienHonBienBan() {
        Map<String, Object> out = service.build(CID, "bidding", PKG, "FE_VENDOR");

        assertThat(partyB(out)).containsEntry("vendorCode", "FE_VENDOR");
        verify(negotiationContractReportRepository, never()).findByBiddingCodeAndCompanyIdAndType(any(), any(), any());
    }
}
