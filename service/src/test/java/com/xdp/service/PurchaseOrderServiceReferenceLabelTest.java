package com.xdp.service;

import com.xdp.dto.PurchaseOrderDTO;
import com.xdp.model.BiddingPackage;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.PurchaseOrder;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.BiddingPackageVendorRepository;
import com.xdp.repository.PurchaseOrderItemRepository;
import com.xdp.repository.PurchaseOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Lỗi beta 26/11/2026 (THE SENTRY, PO-2026-027): người xử lý công việc không phải người tạo PO nên
 * GET /bidding-package trả rỗng (lọc theo phân quyền dữ liệu) → màn chi tiết hiện id trần ở
 * "Bản ghi tham chiếu" và cả hai ô NCC. Chi tiết PO phải tự trả nhãn để FE không phải dò qua danh sách.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PurchaseOrderServiceReferenceLabelTest {

    private static final Long CID = 691550842333440L;
    private static final Long PO_ID = 709239226715392L;
    private static final String PACKAGE_ID = "7f3f07ed-589a-4bd0-9b5c-e04e387bb724";
    private static final String SHORTLIST_ID = "39d8de22-7474-4ece-a203-1d8b933e21fa";

    @Mock
    PurchaseOrderRepository purchaseOrderRepository;
    @Mock
    PurchaseOrderItemRepository purchaseOrderItemRepository;
    @Mock
    BiddingPackageRepository biddingPackageRepository;
    @Mock
    BiddingPackageVendorRepository biddingPackageVendorRepository;

    @InjectMocks
    PurchaseOrderService service;

    private PurchaseOrder po;

    @BeforeEach
    void setUp() {
        po = new PurchaseOrder();
        po.setId(PO_ID);
        po.setCompanyId(CID);
        po.setObjectType("UNDER50");
        po.setReferenceItemId(PACKAGE_ID);
        po.setVendorId(SHORTLIST_ID);
        po.setVendorCode("NCC00003");
        when(purchaseOrderRepository.findByIdAndCompanyId(PO_ID, CID)).thenReturn(Optional.of(po));
        when(purchaseOrderItemRepository.findAllByPurchaseOrderId(PO_ID)).thenReturn(List.of());
    }

    @Test
    void getDetail_fillsPackageAndVendorLabel() {
        BiddingPackage pkg = new BiddingPackage();
        pkg.setId(PACKAGE_ID);
        pkg.setCode("GT-2026-0198");
        pkg.setName("Mua van khóa đường ống cấp nước trục kỹ thuật");
        when(biddingPackageRepository.findByIdAndCompanyId(PACKAGE_ID, CID)).thenReturn(Optional.of(pkg));

        BiddingPackageVendor shortlistRow = new BiddingPackageVendor();
        shortlistRow.setId(SHORTLIST_ID);
        shortlistRow.setCode("NCC00003");
        shortlistRow.setFormalName("Công ty TNHH Sản xuất & Thương mại Giấy Việt Nhật");
        when(biddingPackageVendorRepository.findByIdAndCompanyId(SHORTLIST_ID, CID))
                .thenReturn(Optional.of(shortlistRow));

        PurchaseOrderDTO dto = service.getDetail(PO_ID, CID);

        assertThat(dto.getReferenceItemCode()).isEqualTo("GT-2026-0198");
        assertThat(dto.getReferenceItemName()).isEqualTo("Mua van khóa đường ống cấp nước trục kỹ thuật");
        assertThat(dto.getVendorName()).isEqualTo("Công ty TNHH Sản xuất & Thương mại Giấy Việt Nhật");
    }

    @Test
    void getDetail_leavesLabelNullWhenReferenceMissing() {
        when(biddingPackageRepository.findByIdAndCompanyId(PACKAGE_ID, CID)).thenReturn(Optional.empty());
        when(biddingPackageVendorRepository.findByIdAndCompanyId(SHORTLIST_ID, CID)).thenReturn(Optional.empty());

        PurchaseOrderDTO dto = service.getDetail(PO_ID, CID);

        assertThat(dto.getReferenceItemCode()).isNull();
        assertThat(dto.getReferenceItemName()).isNull();
        assertThat(dto.getVendorName()).isNull();
    }

    @Test
    void getDetail_skipsLabelForOtherObjectType() {
        po.setObjectType("CONTRACT");

        PurchaseOrderDTO dto = service.getDetail(PO_ID, CID);

        assertThat(dto.getReferenceItemCode()).isNull();
        assertThat(dto.getVendorName()).isNull();
    }
}
