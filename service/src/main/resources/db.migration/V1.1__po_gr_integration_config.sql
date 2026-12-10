-- =====================================================================
-- Cấu hình mô hình xử lý E-Bidding: tích hợp PO-GR ERP
-- Lưu ý: dự án đang để spring.jpa.hibernate.ddl-auto=update và flyway disabled,
-- Hibernate sẽ tự tạo bảng. Script này dùng khi cần tạo bảng thủ công.
-- =====================================================================

-- 1. Bảng cấu hình (mỗi công ty 1 bản ghi)
CREATE TABLE IF NOT EXISTS po_gr_integration_config
(
    id               VARCHAR(255) PRIMARY KEY,
    company_id       BIGINT       NOT NULL,
    integrate_po_gr  INTEGER      NOT NULL DEFAULT 0, -- 1: Tích hợp PO-GR, 0: E-Bidding độc lập
    note             VARCHAR(500),
    create_date      TIMESTAMP,
    modified_date    TIMESTAMP,
    create_by        VARCHAR(255),
    update_by        VARCHAR(255),
    version          BIGINT,
    status           INTEGER               DEFAULT 1,
    CONSTRAINT ck_po_gr_integration_config_value CHECK (integrate_po_gr IN (0, 1))
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_po_gr_integration_config_company
    ON po_gr_integration_config (company_id) WHERE status <> 0;

-- 2. Bảng lịch sử thay đổi cấu hình (Audit Log)
CREATE TABLE IF NOT EXISTS po_gr_integration_config_history
(
    id                VARCHAR(255) PRIMARY KEY,
    company_id        BIGINT       NOT NULL,
    config_id         VARCHAR(255) NOT NULL,  -- id bảng po_gr_integration_config
    action_time       TIMESTAMP    NOT NULL,  -- Thời gian
    performer_uid     VARCHAR(255),           -- Người thực hiện (user id)
    performer_name    VARCHAR(255),           -- Người thực hiện (họ tên)
    performer_email   VARCHAR(255),
    old_value         INTEGER,                -- Giá trị cũ (null khi tạo lần đầu)
    old_value_label   VARCHAR(255),
    new_value         INTEGER      NOT NULL,  -- Giá trị mới
    new_value_label   VARCHAR(255),
    note              VARCHAR(500),           -- Ghi chú / Lý do thay đổi
    create_date       TIMESTAMP,
    modified_date     TIMESTAMP,
    create_by         VARCHAR(255),
    update_by         VARCHAR(255),
    version           BIGINT,
    status            INTEGER DEFAULT 1
);

CREATE INDEX IF NOT EXISTS ix_po_gr_integration_config_history_company_time
    ON po_gr_integration_config_history (company_id, action_time DESC);
