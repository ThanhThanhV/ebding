-- Loại mua hàng / Hình thức mua của PR scm-po nhập ngay trên YCMS (trống thì lấy mặc định trong po_gr_integration_config).
-- Hibernate (ddl-auto=update) tự thêm cột; script dùng khi cần thêm thủ công.
ALTER TABLE procurement_request ADD COLUMN IF NOT EXISTS scm_type          VARCHAR(50);
ALTER TABLE procurement_request ADD COLUMN IF NOT EXISTS scm_purchase_type VARCHAR(30);
