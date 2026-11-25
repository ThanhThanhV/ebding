package com.xdp.service;

import com.xdp.command.BidDocumentDto;
import com.xdp.dto.SupplierQuotationDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.BiddingDocument;
import com.xdp.model.SupplierQuotation;
import com.xdp.repository.*;
import com.xdp.utils.constant.Constants;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Mua sắm trực tiếp: Hồ sơ chào giá chỉ định lấy NCC từ báo giá NCC đã phê duyệt; NCC chỉ định chọn khi hồ sơ đang duyệt.
 */
class DirectPurchaseQuotationSelectionTest {

    private static final Long CID = 7L;
    private static final String PKG = "GT-2026-0212";

    private static SupplierQuotation quotation(Long id, String vendor, int version, String state, String pkg) {
        SupplierQuotation q = new SupplierQuotation();
        q.setId(id);
        q.setQuotationCode("BG" + id);
        q.setVendorCode(vendor);
        q.setQuoteVersion(version);
        q.setState(state);
        q.setBiddingPackageCode(pkg);
        q.setStatus(Constants.ENTITY_ACTIVE);
        return q;
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    @MockitoSettings(strictness = Strictness.LENIENT)
    class ApprovedByPackage {
        @Mock SupplierQuotationRepository repository;
        @Mock SupplierQuotationItemRepository itemRepository;
        @Mock com.xdp.workflow.sdk.service.WorkflowService workflowService;
        @InjectMocks SupplierQuotationService service;

        @Test
        void moiNCCChiLayPhienBanDaDuyetMoiNhat() {
            when(repository.findAllByCompanyIdAndBiddingPackageCodeAndStateAndStatus(CID, PKG, "APPROVED", Constants.ENTITY_ACTIVE))
                    .thenReturn(List.of(
                            quotation(1L, "NCC-A", 1, "APPROVED", PKG),
                            quotation(2L, "NCC-A", 3, "APPROVED", PKG),
                            quotation(3L, "NCC-B", 1, "APPROVED", PKG)));
            when(itemRepository.findAllByQuotationCodeAndCompanyId(anyString(), eq(CID))).thenReturn(List.of());

            List<SupplierQuotationDto> result = service.findApprovedByPackage(CID, PKG);

            assertThat(result).extracting(SupplierQuotationDto::getId).containsExactly(2L, 3L);
        }
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    @MockitoSettings(strictness = Strictness.LENIENT)
    class SelectQuotation {
        @Mock BiddingDocumentRepository repository;
        @Mock BiddingDocumentPartRepository biddingDocumentPartRepository;
        @Mock AppraisalBiddingDocumentRepository appraisalBiddingDocumentRepository;
        @Mock VendorSelectionPlanRepository vendorSelectionPlanRepository;
        @Mock EvaluationFormV2Service evaluationFormV2Service;
        @Mock SupplierQuotationRepository supplierQuotationRepository;
        @InjectMocks BiddingDocumentV2Service service;

        private BiddingDocument doc(String state) {
            BiddingDocument d = new BiddingDocument();
            d.setId(10L);
            d.setBiddingCode(PKG);
            d.setState(state);
            d.setStatus(Constants.ENTITY_ACTIVE);
            d.markNotNew(); // như entity nạp từ DB (@PostLoad)
            when(repository.findByCompanyIdAndStatusAndId(CID, Constants.ENTITY_ACTIVE, 10L)).thenReturn(Optional.of(d));
            when(repository.findById(10L)).thenReturn(Optional.of(d));
            return d;
        }

        private void wire() {
            // field @Autowired ngoài constructor → Mockito không tự gán
            ReflectionTestUtils.setField(service, "supplierQuotationRepository", supplierQuotationRepository);
            ReflectionTestUtils.setField(service, "evaluationFormV2Service", evaluationFormV2Service);
        }

        @Test
        void dangDuyet_luuBaoGiaVaMaNCC() {
            wire();
            BiddingDocument d = doc("PENDING");
            when(supplierQuotationRepository.findByIdAndCompanyId(2L, CID))
                    .thenReturn(Optional.of(quotation(2L, "NCC-A", 3, "APPROVED", PKG)));

            BidDocumentDto result = service.selectQuotation(CID, "u1", 10L, 2L);

            assertThat(d.getSelectedQuotationId()).isEqualTo(2L);
            assertThat(d.getSelectedVendor()).isEqualTo("NCC-A");
            verify(repository).save(d);
            assertThat(result.getSelectedQuotationId()).isEqualTo(2L);
        }

        @Test
        void selectQuotation_khongDuocBocTransaction() throws Exception {
            // Lỗi beta 25/11/2026: @Transactional ở đây + getOneBiddingDocument gọi EvaluationFormV2Service (ném
            // evaluation_form_not_exist rồi được catch) → transaction rollback-only → "Transaction silently rolled back".
            var m = BiddingDocumentV2Service.class.getMethod("selectQuotation", Long.class, String.class, Long.class, Long.class);
            assertThat(m.isAnnotationPresent(org.springframework.transaction.annotation.Transactional.class)).isFalse();
        }

        @Test
        void khongODangDuyet_chan() {
            wire();
            doc("APPROVED");
            assertThatThrownBy(() -> service.selectQuotation(CID, "u1", 10L, 2L))
                    .isInstanceOf(BusinessException.class);
            verify(repository, never()).save(any());
        }

        @Test
        void baoGiaChuaDuyet_chan() {
            wire();
            doc("PENDING");
            when(supplierQuotationRepository.findByIdAndCompanyId(2L, CID))
                    .thenReturn(Optional.of(quotation(2L, "NCC-A", 1, "PENDING", PKG)));
            assertThatThrownBy(() -> service.selectQuotation(CID, "u1", 10L, 2L))
                    .isInstanceOf(BusinessException.class);
            verify(repository, never()).save(any());
        }

        @Test
        void duyetHoSoMuaSamTrucTiepChuaChiDinhNCC_chan() {
            wire();
            BiddingDocument d = doc("PENDING");
            d.setBiddingType("DIRECT_PURCHASE");
            assertThatThrownBy(() -> service.syncApprove(CID, "u1", java.util.Map.of("rootId", 10L)))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Chưa chỉ định nhà cung cấp");
            assertThat(d.getState()).isEqualTo("PENDING");
            verify(repository, never()).save(any());
        }

        @Test
        void duyetHoSoDaChiDinhNCC_duocDuyet() {
            wire();
            BiddingDocument d = doc("PENDING");
            d.setBiddingType("DIRECT_PURCHASE");
            d.setSelectedQuotationId(2L);
            service.syncApprove(CID, "u1", java.util.Map.of("rootId", 10L));
            assertThat(d.getState()).isEqualTo(Constants.APPROVED);
            verify(repository).save(d);
        }

        @Test
        void duyetHoSoHinhThucKhac_khongBatChiDinh() {
            wire();
            BiddingDocument d = doc("PENDING");
            d.setBiddingType("COMPETITIVE_OFFER");
            service.syncApprove(CID, "u1", java.util.Map.of("rootId", 10L));
            assertThat(d.getState()).isEqualTo(Constants.APPROVED);
        }

        @Test
        void canApprove_muaSamTrucTiepChuaChiDinh_false() {
            wire();
            BiddingDocument d = doc("PENDING");
            d.setBiddingType("DIRECT_PURCHASE");
            var r = service.checkCanApprove(CID, 10L);
            assertThat(r.get("canApprove")).isEqualTo(false);
            assertThat((String) r.get("reason")).contains("Chưa chỉ định nhà cung cấp");
            assertThat(r.get("selectedQuotationId")).isNull();
        }

        @Test
        void canApprove_daChiDinh_true() {
            wire();
            BiddingDocument d = doc("PENDING");
            d.setBiddingType("DIRECT_PURCHASE");
            d.setSelectedQuotationId(2L);
            var r = service.checkCanApprove(CID, 10L);
            assertThat(r.get("canApprove")).isEqualTo(true);
            assertThat(r.get("reason")).isNull();
            assertThat(r.get("selectedQuotationId")).isEqualTo(2L);
        }

        @Test
        void canApprove_hinhThucKhac_true() {
            wire();
            BiddingDocument d = doc("PENDING");
            d.setBiddingType("COMPETITIVE_OFFER");
            assertThat(service.checkCanApprove(CID, 10L).get("canApprove")).isEqualTo(true);
        }

        @Test
        void canApprove_khongTimThayHoSo_baoLoi() {
            wire();
            assertThatThrownBy(() -> service.checkCanApprove(CID, 999L)).isInstanceOf(BusinessException.class);
        }

        @Test
        void baoGiaKhacGoi_chan() {
            wire();
            doc("PENDING");
            when(supplierQuotationRepository.findByIdAndCompanyId(2L, CID))
                    .thenReturn(Optional.of(quotation(2L, "NCC-A", 1, "APPROVED", "GT-KHAC")));
            assertThatThrownBy(() -> service.selectQuotation(CID, "u1", 10L, 2L))
                    .isInstanceOf(BusinessException.class);
            verify(repository, never()).save(any());
        }
    }
}
