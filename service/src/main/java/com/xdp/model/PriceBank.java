package com.xdp.model;

import com.xdp.dto.PriceBankDto;
import com.xdp.import_excel.ImportExcelPriceBank;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "price_bank")
public class PriceBank extends PersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private Integer priceSource;               // Nguồn giá (enum dạng String)

    private String vendorId;                  // Nhà cung cấp

    private Long itemId;                    // Hàng hóa dịch vụ

    private String unitId;                    // Đơn vị tính

    @Column(precision = 18, scale = 4)
    private BigDecimal unitPrice;             // Đơn giá

    private String currencyId;                // Loại tiền tệ

    @Column(precision = 5, scale = 2)
    private BigDecimal taxRate;               // Thuế suất (%)

    private String biddingPackageId;          // Gói thầu liên quan

    private Long contractId;                // Hợp đồng liên quan
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant effectiveDate;               // Mốc thời gian

    @Column(columnDefinition = "TEXT")
    private String notes;                     // Ghi chú

    private Boolean isActive = true;          // Sử dụng

    private BigDecimal materialPrice; // Đơn giá vật tư
    private BigDecimal materialTaxRate; // Thuế suất vật tư %

    private BigDecimal servicePrice; // Đơn giá thi công/dịch vụ
    private BigDecimal serviceTaxRate; // Thuế suất thi công/dịch vụ %
    private String zone;
    private Long subCode;

    /** {@link #itemId} thuộc danh mục hàng MD mới (bảng item, /v2/item). */
    public static final String ITEM_CATALOG_V2 = "V2";

    /**
     * Danh mục mà {@link #itemId} trỏ tới: {@link #ITEM_CATALOG_V2} = MD mới; null = dữ liệu cũ, id theo danh mục
     * ebidding-md-v2 chưa chuyển (POST /price-bank/migrate-item-ids). Hai danh mục khác dãy id nên phải đánh dấu,
     * không suy ra từ giá trị id.
     */
    @Column(length = 10)
    private String itemCatalog;

    /** Nguồn giá: 1 thị trường, 2 giá chọn thầu, 3 hợp đồng, 4 quyết toán hợp đồng, 5 giá nhập kho. */
    public static final int PRICE_SOURCE_MARKET = 1;
    public static final int PRICE_SOURCE_BID_SELECTION = 2;
    public static final int PRICE_SOURCE_INVENTORY_RECEIPT = 5;

    /** Bản ghi do hệ thống tự đẩy từ báo giá NCC (mua sắm trực tiếp). */
    public static final String SOURCE_SUPPLIER_QUOTATION = "SUPPLIER_QUOTATION";
    /** Bản ghi do hệ thống tự đẩy từ báo giá chào hàng cạnh tranh. */
    public static final String SOURCE_COMPETITIVE_QUOTATION = "COMPETITIVE_QUOTATION";
    /** Bản ghi do hệ thống tự đẩy từ HSDT của nhà thầu trúng thầu khi kết quả LCNT được duyệt. */
    public static final String SOURCE_BIDDING_RESULT = "BIDDING_RESULT";
    /** Bản ghi do hệ thống tự kéo từ phiếu nhập kho mua hàng đã duyệt (scm-inv). */
    public static final String SOURCE_INVENTORY_RECEIPT = "INVENTORY_RECEIPT";

    /**
     * Bản ghi tạo tự động: loại chứng từ nguồn (SOURCE_*); null = nhập tay / import. Dùng để cập nhật đúng bản ghi
     * khi chứng từ nguồn duyệt lại, không đụng tới bản ghi người dùng tự nhập.
     */
    @Column(length = 30)
    private String sourceType;

    /** Mã chứng từ nguồn: mã báo giá / mã gói thầu / mã phiếu nhập kho#id dòng. */
    @Column(length = 100)
    private String sourceRef;

    // Phương thức tĩnh để chuyển đổi từ DTO sang Entity
    public static PriceBank of(Long companyId, String uid, PriceBankDto dto) {
        return PriceBank.builder()
                .id(dto.getId())
                .companyId(companyId)
                .status(dto.getStatus() == null ? 1 : dto.getStatus())
                .createBy(uid)
                .createDate(dto.getCreateDate())
                .updateBy(uid)
                .modifiedDate(dto.getModifiedDate())
                .version(dto.getVersion())
                .priceSource(dto.getPriceSource())
                .vendorId(dto.getVendorId())
                .itemId(dto.getItemId())
                .unitId(dto.getUnitId())
                .unitPrice(dto.getUnitPrice())
                .currencyId(dto.getCurrencyId())
                .taxRate(dto.getTaxRate())
                .biddingPackageId(dto.getBiddingPackageId())
                .contractId(dto.getContractId())
                .effectiveDate(dto.getEffectiveDate())
                .notes(dto.getNotes())
                .isActive(dto.getIsActive())
                .materialPrice(dto.getMaterialPrice())
                .materialTaxRate(dto.getMaterialTaxRate())
                .servicePrice(dto.getServicePrice())
                .serviceTaxRate(dto.getServiceTaxRate())
                .zone(dto.getZone())
                .subCode(dto.getSubCode())
                .build();
    }

    public static PriceBank of(Long cid, String uid, ImportExcelPriceBank request) {
        return PriceBank.builder()
                .companyId(cid)
                .createBy(uid)
                .updateBy(uid)
                .priceSource(request.getPriceSource())
                .unitPrice(request.getUnitPrice())
                .taxRate(request.getTaxRate())
                .effectiveDate(request.getEffectiveDate())
                .biddingPackageId(request.getBiddingPackageId())
                .contractId(request.getContractId())
                .notes(request.getNotes())
                .isActive(request.getIsActive())
                .materialPrice(request.getMaterialPrice())
                .materialTaxRate(request.getMaterialTaxRate())
                .servicePrice(request.getServicePrice())
                .serviceTaxRate(request.getServiceTaxRate())
                .zone(request.getZone())
                .subCode(request.getSubCode())
                .itemCatalog(ITEM_CATALOG_V2) // import tra mã hàng theo danh mục MD mới
                .build();
    }
}