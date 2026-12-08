CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    code VARCHAR(64) NOT NULL UNIQUE,
    data_scope TINYINT NOT NULL DEFAULT 1 COMMENT '1 全部数据 4 仅本人数据',
    perms TEXT COMMENT '空格分隔的权限编码',
    status TINYINT NOT NULL DEFAULT 1,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '角色';

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL,
    nickname VARCHAR(64) NOT NULL,
    role_id BIGINT NOT NULL,
    phone VARCHAR(32) DEFAULT NULL,
    email VARCHAR(128) DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 正常 0 停用',
    remark VARCHAR(255) DEFAULT NULL,
    last_login_time DATETIME DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    KEY idx_user_role (role_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '用户';

CREATE TABLE IF NOT EXISTS cfg_tax_rate (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    rate DECIMAL(8, 4) NOT NULL,
    category VARCHAR(32) DEFAULT NULL,
    effective_from DATE DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '税率配置';

CREATE TABLE IF NOT EXISTS cfg_tax_code (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    category VARCHAR(32) DEFAULT NULL,
    rate DECIMAL(8, 4) DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '税收分类编码';

CREATE TABLE IF NOT EXISTS cfg_tax_org (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    tax_no VARCHAR(32) DEFAULT NULL,
    org_type VARCHAR(16) DEFAULT NULL COMMENT 'HQ/BRANCH',
    status TINYINT NOT NULL DEFAULT 1,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '纳税主体';

CREATE TABLE IF NOT EXISTS ins_policy (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    policy_no VARCHAR(32) NOT NULL UNIQUE,
    holder_name VARCHAR(128) NOT NULL,
    product_name VARCHAR(128) NOT NULL,
    insurance_type VARCHAR(32) DEFAULT NULL,
    org_id BIGINT NOT NULL,
    premium_amount DECIMAL(16, 2) NOT NULL COMMENT '含税保费',
    net_amount DECIMAL(16, 2) NOT NULL COMMENT '不含税金额',
    tax_rate DECIMAL(8, 4) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(16, 2) NOT NULL DEFAULT 0,
    exempt_flag TINYINT NOT NULL DEFAULT 0,
    tax_period VARCHAR(7) NOT NULL,
    issue_date DATE DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 待开票 2 已开票 3 已红冲',
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    KEY idx_policy_org (org_id),
    KEY idx_policy_period (tax_period),
    KEY idx_policy_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '保单/保费';

CREATE TABLE IF NOT EXISTS sales_invoice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    invoice_no VARCHAR(32) NOT NULL UNIQUE,
    invoice_code VARCHAR(32) DEFAULT NULL,
    policy_id BIGINT DEFAULT NULL,
    org_id BIGINT DEFAULT NULL,
    buyer_name VARCHAR(128) DEFAULT NULL,
    invoice_type VARCHAR(16) NOT NULL COMMENT 'BLUE/RED/EXEMPT',
    amount DECIMAL(16, 2) NOT NULL DEFAULT 0,
    tax_rate DECIMAL(8, 4) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(16, 2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(16, 2) NOT NULL DEFAULT 0,
    tax_period VARCHAR(7) NOT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 开票中 2 已开具 3 已红冲 4 开票失败',
    original_invoice_id BIGINT DEFAULT NULL,
    red_reason VARCHAR(255) DEFAULT NULL,
    tax_bureau_serial VARCHAR(64) DEFAULT NULL,
    issued_at DATETIME DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    KEY idx_sales_period (tax_period),
    KEY idx_sales_policy (policy_id),
    KEY idx_sales_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '销项发票';

CREATE TABLE IF NOT EXISTS input_invoice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    invoice_code VARCHAR(32) DEFAULT NULL,
    invoice_no VARCHAR(32) NOT NULL,
    supplier_name VARCHAR(128) NOT NULL,
    supplier_tax_no VARCHAR(32) DEFAULT NULL,
    invoice_type VARCHAR(16) DEFAULT 'SPECIAL',
    category VARCHAR(32) DEFAULT NULL,
    amount DECIMAL(16, 2) NOT NULL DEFAULT 0,
    tax_rate DECIMAL(8, 4) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(16, 2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(16, 2) NOT NULL DEFAULT 0,
    invoice_date DATE DEFAULT NULL,
    tax_period VARCHAR(7) NOT NULL,
    deductible_flag TINYINT NOT NULL DEFAULT 1,
    verify_status VARCHAR(16) NOT NULL DEFAULT 'UNVERIFIED' COMMENT 'UNVERIFIED/VERIFIED/FAILED',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 待认证 2 已认证 3 已转出 4 异常',
    source VARCHAR(32) DEFAULT 'MANUAL',
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    UNIQUE KEY uk_input_invoice (invoice_code, invoice_no),
    KEY idx_input_period (tax_period),
    KEY idx_input_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '进项发票';

CREATE TABLE IF NOT EXISTS input_transfer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tax_period VARCHAR(7) NOT NULL,
    source VARCHAR(32) NOT NULL COMMENT 'FEE_CONTROL/PAYMENT/MANUAL',
    source_bill_no VARCHAR(64) DEFAULT NULL,
    input_invoice_id BIGINT DEFAULT NULL,
    invoice_no VARCHAR(32) DEFAULT NULL,
    reason_code VARCHAR(32) DEFAULT NULL,
    reason_name VARCHAR(64) DEFAULT NULL,
    transfer_amount DECIMAL(16, 2) NOT NULL DEFAULT 0,
    exempt_sales DECIMAL(16, 2) DEFAULT NULL,
    total_sales DECIMAL(16, 2) DEFAULT NULL,
    undivided_input_tax DECIMAL(16, 2) DEFAULT NULL,
    ratio DECIMAL(8, 4) DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 已接收 2 已校验 3 校验失败 4 已入表',
    external_id VARCHAR(64) DEFAULT NULL,
    idempotency_key VARCHAR(128) DEFAULT NULL,
    version INT NOT NULL DEFAULT 1,
    error_msg VARCHAR(500) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    UNIQUE KEY uk_transfer_idem (idempotency_key),
    KEY idx_transfer_period (tax_period),
    KEY idx_transfer_source (source),
    KEY idx_transfer_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '进项转出';

CREATE TABLE IF NOT EXISTS tax_return (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tax_period VARCHAR(7) NOT NULL,
    org_id BIGINT NOT NULL,
    output_tax DECIMAL(16, 2) NOT NULL DEFAULT 0,
    input_tax DECIMAL(16, 2) NOT NULL DEFAULT 0,
    transfer_out DECIMAL(16, 2) NOT NULL DEFAULT 0,
    opening_credit DECIMAL(16, 2) NOT NULL DEFAULT 0,
    deductible_input DECIMAL(16, 2) NOT NULL DEFAULT 0,
    payable_tax DECIMAL(16, 2) NOT NULL DEFAULT 0,
    surcharge DECIMAL(16, 2) NOT NULL DEFAULT 0,
    total_payable DECIMAL(16, 2) NOT NULL DEFAULT 0,
    credit_forward DECIMAL(16, 2) NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 草稿 2 已生成 3 已申报 4 已缴款 5 申报失败',
    tax_bureau_no VARCHAR(64) DEFAULT NULL,
    submitted_at DATETIME DEFAULT NULL,
    paid_at DATETIME DEFAULT NULL,
    voucher_no VARCHAR(64) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    UNIQUE KEY uk_return_period_org (tax_period, org_id),
    KEY idx_return_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '增值税申报表';

CREATE TABLE IF NOT EXISTS integration_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    channel VARCHAR(32) NOT NULL COMMENT 'TAX_BUREAU/FEE_CONTROL/PAYMENT',
    direction VARCHAR(8) DEFAULT NULL COMMENT 'IN/OUT',
    action VARCHAR(32) DEFAULT NULL,
    source_system VARCHAR(32) DEFAULT NULL,
    external_id VARCHAR(64) DEFAULT NULL,
    idempotency_key VARCHAR(128) DEFAULT NULL,
    request_body LONGTEXT,
    response_body LONGTEXT,
    status VARCHAR(16) DEFAULT NULL COMMENT 'SUCCESS/FAILED/PARTIAL',
    error_msg VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    KEY idx_log_channel (channel),
    KEY idx_log_key (idempotency_key),
    KEY idx_log_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '集成调用日志';