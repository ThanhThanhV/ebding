-- =====================================================================
-- Đồng bộ YCMS (PR ebidding) sang PR scm-po khi bật tích hợp PO-GR
-- Lưu ý: dự án đang để spring.jpa.hibernate.ddl-auto=update và flyway disabled,
-- Hibernate tự thêm cột. Script này dùng khi cần thêm cột thủ công.
-- =====================================================================

-- 1. Giá trị mặc định cho PR scm-po (YCMS không có hai trường này)
ALTER TABLE po_gr_integration_config ADD COLUMN IF NOT EXISTS default_scm_type          VARCHAR(50);
ALTER TABLE po_gr_integration_config ADD COLUMN IF NOT EXISTS default_scm_purchase_type VARCHAR(30);

-- 2. Trạng thái đồng bộ trên YCMS
ALTER TABLE procurement_request ADD COLUMN IF NOT EXISTS scm_pr_code      VARCHAR(255);
ALTER TABLE procurement_request ADD COLUMN IF NOT EXISTS scm_pr_id        BIGINT;
ALTER TABLE procurement_request ADD COLUMN IF NOT EXISTS scm_sync_state   VARCHAR(255);
ALTER TABLE procurement_request ADD COLUMN IF NOT EXISTS scm_sync_message VARCHAR(5000);
ALTER TABLE procurement_request ADD COLUMN IF NOT EXISTS scm_synced_at    TIMESTAMP WITH TIME ZONE;
