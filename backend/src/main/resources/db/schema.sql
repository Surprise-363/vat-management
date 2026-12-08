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

CREATE TABLE IF NOT EXISTS src_event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    source_system VARCHAR(32) NOT NULL,
    event_type VARCHAR(32) NOT NULL COMMENT 'POLICY_NEW/POLICY_ENDORSE/POLICY_CANCEL/PREMIUM_RECEIPT/CLAIM_PAYMENT/COMMISSION_SETTLEMENT',
    source_event_id VARCHAR(64) NOT NULL,
    business_no VARCHAR(64) DEFAULT NULL,
    policy_no VARCHAR(32) DEFAULT NULL,
    org_id BIGINT DEFAULT NULL,
    party_name VARCHAR(128) DEFAULT NULL,
    product_name VARCHAR(128) DEFAULT NULL,
    insurance_type VARCHAR(32) DEFAULT NULL,
    category VARCHAR(32) DEFAULT NULL,
    amount DECIMAL(16, 2) DEFAULT NULL,
    tax_rate DECIMAL(8, 4) DEFAULT NULL,
    tax_amount DECIMAL(16, 2) DEFAULT NULL,
    event_date DATE DEFAULT NULL,
    tax_period VARCHAR(7) DEFAULT NULL,
    payload_json LONGTEXT,
    batch_no VARCHAR(32) DEFAULT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'RECEIVED' COMMENT 'RECEIVED/TRANSFORMED/ERROR/IGNORED',
    error_msg VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    UNIQUE KEY uk_src_event (source_system, source_event_id),
    KEY idx_src_status (status),
    KEY idx_src_period (tax_period),
    KEY idx_src_business (business_no)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '源系统业务事件接入';

CREATE TABLE IF NOT EXISTS invoice_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_no VARCHAR(32) NOT NULL UNIQUE,
    request_type VARCHAR(16) NOT NULL COMMENT 'SALES/SALES_RED',
    source_system VARCHAR(32) DEFAULT NULL,
    source_event_id VARCHAR(64) DEFAULT NULL,
    policy_id BIGINT DEFAULT NULL,
    org_id BIGINT DEFAULT NULL,
    buyer_name VARCHAR(128) DEFAULT NULL,
    amount DECIMAL(16, 2) NOT NULL DEFAULT 0,
    tax_rate DECIMAL(8, 4) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(16, 2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(16, 2) NOT NULL DEFAULT 0,
    tax_period VARCHAR(7) NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/PROCESSING/ISSUED/FAILED/CANCELLED',
    invoice_id BIGINT DEFAULT NULL,
    error_msg VARCHAR(500) DEFAULT NULL,
    retry_count INT NOT NULL DEFAULT 0,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    KEY idx_req_status (status),
    KEY idx_req_period (tax_period),
    KEY idx_req_policy (policy_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '开票请求';

CREATE TABLE IF NOT EXISTS batch_job (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_code VARCHAR(64) NOT NULL UNIQUE,
    job_name VARCHAR(128) NOT NULL,
    job_group VARCHAR(32) DEFAULT NULL,
    cron_expr VARCHAR(64) DEFAULT NULL,
    enabled TINYINT NOT NULL DEFAULT 0,
    status VARCHAR(16) NOT NULL DEFAULT 'IDLE' COMMENT 'IDLE/RUNNING',
    last_run_time DATETIME DEFAULT NULL,
    next_run_time DATETIME DEFAULT NULL,
    last_result VARCHAR(16) DEFAULT NULL,
    last_message VARCHAR(500) DEFAULT NULL,
    params_json VARCHAR(1000) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '批处理作业定义';

CREATE TABLE IF NOT EXISTS batch_job_instance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_id BIGINT NOT NULL,
    job_code VARCHAR(64) NOT NULL,
    batch_no VARCHAR(32) NOT NULL,
    trigger_type VARCHAR(16) NOT NULL COMMENT 'CRON/MANUAL',
    status VARCHAR(16) NOT NULL COMMENT 'RUNNING/SUCCESS/FAILED/PARTIAL',
    start_time DATETIME DEFAULT NULL,
    end_time DATETIME DEFAULT NULL,
    duration_ms BIGINT DEFAULT NULL,
    total_count INT DEFAULT 0,
    success_count INT DEFAULT 0,
    fail_count INT DEFAULT 0,
    message VARCHAR(1000) DEFAULT NULL,
    params_json VARCHAR(1000) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    KEY idx_instance_job (job_code),
    KEY idx_instance_status (status),
    KEY idx_instance_time (start_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '批处理实例';

CREATE TABLE IF NOT EXISTS batch_step_instance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    instance_id BIGINT NOT NULL,
    step_code VARCHAR(64) NOT NULL,
    step_name VARCHAR(128) DEFAULT NULL,
    status VARCHAR(16) NOT NULL,
    read_count INT DEFAULT 0,
    write_count INT DEFAULT 0,
    skip_count INT DEFAULT 0,
    start_time DATETIME DEFAULT NULL,
    end_time DATETIME DEFAULT NULL,
    message VARCHAR(1000) DEFAULT NULL,
    KEY idx_step_instance (instance_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '批处理步骤实例';

CREATE TABLE IF NOT EXISTS tax_form_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    form_code VARCHAR(64) NOT NULL,
    form_name VARCHAR(128) NOT NULL,
    form_type VARCHAR(16) NOT NULL COMMENT 'MAIN/SCHEDULE',
    version VARCHAR(32) NOT NULL,
    effective_from DATE DEFAULT NULL,
    effective_to DATE DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    description VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    UNIQUE KEY uk_form_version (form_code, version)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '申报表模板';

CREATE TABLE IF NOT EXISTS tax_form_line (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    template_id BIGINT NOT NULL,
    line_code VARCHAR(32) NOT NULL,
    parent_code VARCHAR(32) DEFAULT NULL,
    line_name VARCHAR(128) NOT NULL,
    line_type VARCHAR(16) NOT NULL DEFAULT 'NUMBER',
    sort_no INT NOT NULL DEFAULT 0,
    data_source VARCHAR(64) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    UNIQUE KEY uk_template_line (template_id, line_code),
    KEY idx_template_sort (template_id, sort_no)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '申报表模板行';

CREATE TABLE IF NOT EXISTS tax_return_form (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    return_id BIGINT NOT NULL,
    template_id BIGINT NOT NULL,
    form_code VARCHAR(64) NOT NULL,
    form_name VARCHAR(128) NOT NULL,
    form_type VARCHAR(16) NOT NULL,
    version VARCHAR(32) DEFAULT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'GENERATED',
    generated_at DATETIME DEFAULT NULL,
    data_json LONGTEXT,
    create_time DATETIME DEFAULT NULL,
    UNIQUE KEY uk_return_form (return_id, form_code),
    KEY idx_form_return (return_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '申报表表单实例';

CREATE TABLE IF NOT EXISTS tax_return_form_line (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    form_id BIGINT NOT NULL,
    line_code VARCHAR(32) NOT NULL,
    line_name VARCHAR(128) NOT NULL,
    sort_no INT NOT NULL DEFAULT 0,
    amount DECIMAL(18, 2) NOT NULL DEFAULT 0,
    data_source VARCHAR(64) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    KEY idx_form_line (form_id, sort_no)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '申报表表单行数据';

CREATE TABLE IF NOT EXISTS cfg_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_code VARCHAR(64) NOT NULL UNIQUE,
    rule_name VARCHAR(128) NOT NULL,
    rule_type VARCHAR(32) NOT NULL COMMENT 'EXEMPTION/TAX_OBLIGATION/INPUT_TRANSFER/SURTAX/ALERT',
    condition_json VARCHAR(2000) DEFAULT NULL,
    action_json VARCHAR(2000) DEFAULT NULL,
    priority INT NOT NULL DEFAULT 100,
    effective_from DATE DEFAULT NULL,
    effective_to DATE DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    version VARCHAR(32) DEFAULT NULL,
    description VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '税政规则';

CREATE TABLE IF NOT EXISTS cfg_mapping (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    mapping_type VARCHAR(32) NOT NULL COMMENT 'PRODUCT_TAX_CODE/EXPENSE_CATEGORY/REASON_RETURN_LINE/ORG_CONSOLIDATION',
    source_code VARCHAR(64) NOT NULL,
    source_name VARCHAR(128) DEFAULT NULL,
    target_code VARCHAR(64) DEFAULT NULL,
    target_name VARCHAR(128) DEFAULT NULL,
    rate DECIMAL(8, 4) DEFAULT NULL,
    priority INT NOT NULL DEFAULT 100,
    status TINYINT NOT NULL DEFAULT 1,
    effective_from DATE DEFAULT NULL,
    effective_to DATE DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    KEY idx_mapping_type (mapping_type, source_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '税务映射';

CREATE TABLE IF NOT EXISTS cfg_tax_calendar (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tax_period VARCHAR(7) NOT NULL UNIQUE,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    filing_deadline DATE DEFAULT NULL,
    payment_deadline DATE DEFAULT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN/CLOSED',
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '税期日历';

CREATE TABLE IF NOT EXISTS cfg_channel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    channel_code VARCHAR(64) NOT NULL UNIQUE,
    channel_name VARCHAR(128) NOT NULL,
    channel_type VARCHAR(32) DEFAULT NULL COMMENT 'TAX_BUREAU/INVOICE_PLATFORM',
    mode VARCHAR(32) DEFAULT NULL COMMENT 'mock/leqi/etax/vendor',
    endpoint VARCHAR(255) DEFAULT NULL,
    cert_alias VARCHAR(64) DEFAULT NULL,
    timeout_ms INT DEFAULT 30000,
    status TINYINT NOT NULL DEFAULT 1,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '税局/发票通道配置';

CREATE TABLE IF NOT EXISTS cfg_org_consolidation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    org_id BIGINT NOT NULL UNIQUE,
    parent_id BIGINT DEFAULT NULL,
    consolidation_type VARCHAR(16) NOT NULL DEFAULT 'BRANCH' COMMENT 'HQ/BRANCH',
    prepay_rate DECIMAL(8, 4) DEFAULT 0,
    share_ratio DECIMAL(8, 4) DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '总分机构汇总配置';