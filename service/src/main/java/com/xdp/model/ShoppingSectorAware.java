package com.xdp.model;

/**
 * Dòng hàng hoá/dịch vụ có lưu lĩnh vực mua sắm (cột shopping_sector_id).
 * <p>
 * Lĩnh vực lưu nguyên theo giá trị FE truyền trên dòng khi lưu chứng từ, BE không tra MD. FE không truyền khi cập nhật
 * thì dòng đã có giữ giá trị đã lưu ({@link com.xdp.config.ShoppingSectorSaveAspect}). MD đổi lĩnh vực của mã hàng
 * không làm đổi chứng từ đã lưu; màn chi tiết và bộ lọc danh sách chỉ đọc giá trị đã lưu.
 */
public interface ShoppingSectorAware {

    Long getCompanyId();

    Long getShoppingSectorId();

    void setShoppingSectorId(Long shoppingSectorId);

    /** Mã hàng của dòng (chỉ API backfill dữ liệu cũ dùng để tra MD). Không phải getter để JPA/Jackson bỏ qua. */
    String shoppingSectorItemCode();
}
