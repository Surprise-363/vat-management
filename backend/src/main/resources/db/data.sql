INSERT IGNORE INTO sys_role (id, name, code, data_scope, perms, status, remark, create_time, update_time) VALUES
(1, '超级管理员', 'admin', 1, NULL, 1, '系统内置角色，拥有全部权限', NOW(), NOW()),
(2, '税务经理', 'taxmanager', 1,
 'vat:dashboard:view vat:output:list vat:output:add vat:output:invoice vat:output:red vat:input:list vat:input:add vat:input:verify vat:input:certify vat:transfer:list vat:transfer:manual vat:transfer:import vat:filing:list vat:filing:generate vat:filing:submit vat:filing:pay vat:recon:view vat:taxbureau:view vat:config:list vat:config:edit system:user:list system:role:list',
 1, '负责销项、进项、申报与配置管理', NOW(), NOW()),
(3, '税务专员', 'taxops', 1,
 'vat:dashboard:view vat:output:list vat:output:invoice vat:input:list vat:input:verify vat:input:certify vat:transfer:list vat:transfer:import vat:filing:list vat:filing:generate vat:recon:view vat:taxbureau:view vat:config:list',
 1, '负责日常开票、认证、转出与申报准备', NOW(), NOW());

INSERT IGNORE INTO cfg_tax_rate (id, name, rate, category, effective_from, status, remark, create_time, update_time) VALUES
(1, '保险服务', 0.0600, '保险服务', '2026-01-01', 1, '财产保险、责任保险等', NOW(), NOW()),
(2, '保险代理服务', 0.0600, '经纪代理', '2026-01-01', 1, '手续费与佣金', NOW(), NOW()),
(3, '修理修配劳务', 0.1300, '货物劳务', '2026-01-01', 1, '车险维修与零配件', NOW(), NOW()),
(4, '救援服务', 0.0600, '现代服务', '2026-01-01', 1, '道路救援与拖车', NOW(), NOW()),
(5, '公估咨询服务', 0.0600, '现代服务', '2026-01-01', 1, '公估、查勘、咨询', NOW(), NOW()),
(6, '交通运输服务', 0.0900, '交通运输', '2026-01-01', 1, '货物运输', NOW(), NOW()),
(7, '免税项目', 0.0000, '免税', '2026-01-01', 1, '农险、出口货物保险', NOW(), NOW()),
(8, '简易计税', 0.0300, '简易计税', '2026-01-01', 1, '演示配置', NOW(), NOW());

INSERT IGNORE INTO cfg_tax_code (id, code, name, category, rate, status, remark, create_time, update_time) VALUES
(1, '3060101', '保险服务', '保险服务', 0.0600, 1, '财产保险主税率', NOW(), NOW()),
(2, '3060201', '保险代理服务', '经纪代理', 0.0600, 1, '手续费佣金', NOW(), NOW()),
(3, '1040101', '修理修配劳务', '货物劳务', 0.1300, 1, '车辆维修', NOW(), NOW()),
(4, '3040401', '救援服务', '现代服务', 0.0600, 1, '道路救援', NOW(), NOW()),
(5, '3040601', '公估咨询服务', '现代服务', 0.0600, 1, '公估查勘', NOW(), NOW()),
(6, '3010101', '交通运输服务', '交通运输', 0.0900, 1, '货物运输', NOW(), NOW()),
(7, '0000000', '免税项目', '免税', 0.0000, 1, '农险、出口货物保险', NOW(), NOW());

INSERT IGNORE INTO cfg_tax_org (id, code, name, tax_no, org_type, status, remark, create_time, update_time) VALUES
(1, 'HQ', '总公司', '91310000MA1FL00001', 'HQ', 1, '汇总纳税主体', NOW(), NOW()),
(2, 'SH', '上海分公司', '91310000MA1FL00002', 'BRANCH', 1, '分支机构', NOW(), NOW()),
(3, 'GD', '广东分公司', '91440000MA1FL00003', 'BRANCH', 1, '分支机构', NOW(), NOW());

INSERT IGNORE INTO ins_policy (id, policy_no, holder_name, product_name, insurance_type, org_id, premium_amount, net_amount, tax_rate, tax_amount, exempt_flag, tax_period, issue_date, status, remark, create_time, update_time) VALUES
(1, 'P202612001', '华腾科技有限公司', '商业车险', '车险', 2, 12000.00, 11320.75, 0.0600, 679.25, 0, DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 5 DAY), 2, '已开具蓝票', NOW(), NOW()),
(2, 'P202612002', '云启信息技术股份有限公司', '企业财产一切险', '企财险', 1, 36000.00, 33962.26, 0.0600, 2037.74, 0, DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 3 DAY), 2, '已开具蓝票', NOW(), NOW()),
(3, 'P202612003', '恒远精密制造有限公司', '产品责任险', '责任险', 3, 25000.00, 23584.91, 0.0600, 1415.09, 0, DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 2 DAY), 2, '已开具蓝票', NOW(), NOW()),
(4, 'P202612004', '金桥农业发展有限公司', '种植业保险', '农险', 2, 80000.00, 80000.00, 0.0000, 0.00, 1, DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 4 DAY), 2, '农险免税，已开具免税发票', NOW(), NOW()),
(5, 'P202612005', '星联传媒集团有限公司', '出口货物运输保险', '出口险', 1, 18000.00, 18000.00, 0.0000, 0.00, 1, DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1, '出口货物保险免税，待开票', NOW(), NOW()),
(6, 'P202612006', '蓝湾生物医药股份有限公司', '货物运输险', '货运险', 3, 8000.00, 7547.17, 0.0600, 452.83, 0, DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1, '待开票', NOW(), NOW()),
(7, 'P202611001', '华腾科技有限公司', '商业车险', '车险', 2, 15000.00, 14150.94, 0.0600, 849.06, 0, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 33 DAY), 2, '上月已开票', NOW(), NOW()),
(8, 'P202611002', '云启信息技术股份有限公司', '企业财产一切险', '企财险', 1, 60000.00, 56603.77, 0.0600, 3396.23, 0, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 26 DAY), 2, '上月已开票', NOW(), NOW()),
(9, 'P202611003', '恒远精密制造有限公司', '产品责任险', '责任险', 3, 20000.00, 18867.92, 0.0600, 1132.08, 0, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 18 DAY), 2, '上月已开票', NOW(), NOW()),
(10, 'P202610001', '极目智能科技有限公司', '商业车险', '车险', 2, 10000.00, 9433.96, 0.0600, 566.04, 0, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 62 DAY), 2, '历史已开票', NOW(), NOW()),
(11, 'P202610002', '山海新能源集团有限公司', '养殖业保险', '农险', 3, 50000.00, 50000.00, 0.0000, 0.00, 1, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 55 DAY), 2, '农险免税', NOW(), NOW()),
(12, 'P202609001', '澄明医疗器械有限公司', '企业财产一切险', '企财险', 1, 30000.00, 28301.89, 0.0600, 1698.11, 0, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 3 MONTH), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 92 DAY), 2, '历史已开票', NOW(), NOW()),
(13, 'P202608001', '漫游文旅集团有限公司', '商业车险', '车险', 2, 22000.00, 20754.72, 0.0600, 1245.28, 0, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 4 MONTH), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 122 DAY), 2, '历史已开票', NOW(), NOW()),
(14, 'P202607001', '新程汽车零部件股份有限公司', '产品责任险', '责任险', 3, 16000.00, 15094.34, 0.0600, 905.66, 0, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 5 MONTH), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 152 DAY), 2, '历史已开票', NOW(), NOW()),
(15, 'P202612007', '拾光新零售有限公司', '商业车险', '车险', 2, 9000.00, 8490.57, 0.0600, 509.43, 0, DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 6 DAY), 3, '已红冲', NOW(), NOW()),
(16, 'P202612008', '天工建筑设计研究院', '企业财产一切险', '企财险', 1, 40000.00, 37735.85, 0.0600, 2264.15, 0, DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 2 DAY), 2, '已开具蓝票', NOW(), NOW()),
(17, 'P202612009', '金桥农业发展有限公司', '种植业保险', '农险', 2, 65000.00, 65000.00, 0.0000, 0.00, 1, DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 3 DAY), 1, '农险免税，待开票', NOW(), NOW()),
(18, 'P202612010', '华腾科技有限公司', '货物运输险', '货运险', 3, 7000.00, 6603.77, 0.0600, 396.23, 0, DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1, '待开票', NOW(), NOW());

INSERT IGNORE INTO sales_invoice (id, invoice_no, invoice_code, policy_id, org_id, buyer_name, invoice_type, amount, tax_rate, tax_amount, total_amount, tax_period, status, original_invoice_id, red_reason, tax_bureau_serial, issued_at, remark, create_time, update_time) VALUES
(1, 'INV2026120001', '031001', 1, 2, '华腾科技有限公司', 'BLUE', 11320.75, 0.0600, 679.25, 12000.00, DATE_FORMAT(CURDATE(), '%Y-%m'), 2, NULL, NULL, 'TB202612010001', DATE_SUB(NOW(), INTERVAL 5 DAY), '保险服务蓝票', NOW(), NOW()),
(2, 'INV2026120002', '031001', 2, 1, '云启信息技术股份有限公司', 'BLUE', 33962.26, 0.0600, 2037.74, 36000.00, DATE_FORMAT(CURDATE(), '%Y-%m'), 2, NULL, NULL, 'TB202612010002', DATE_SUB(NOW(), INTERVAL 3 DAY), '保险服务蓝票', NOW(), NOW()),
(3, 'INV2026120003', '031001', 4, 2, '金桥农业发展有限公司', 'EXEMPT', 80000.00, 0.0000, 0.00, 80000.00, DATE_FORMAT(CURDATE(), '%Y-%m'), 2, NULL, NULL, 'TB202612010003', DATE_SUB(NOW(), INTERVAL 4 DAY), '农险免税发票', NOW(), NOW()),
(4, 'INV2026120004', '031001', 15, 2, '拾光新零售有限公司', 'BLUE', 8490.57, 0.0600, 509.43, 9000.00, DATE_FORMAT(CURDATE(), '%Y-%m'), 3, NULL, NULL, 'TB202612010004', DATE_SUB(NOW(), INTERVAL 6 DAY), '已被红冲', NOW(), NOW()),
(5, 'INV2026120005', '031001', 15, 2, '拾光新零售有限公司', 'RED', -8490.57, 0.0600, -509.43, -9000.00, DATE_FORMAT(CURDATE(), '%Y-%m'), 2, 4, '客户退保', 'TB202612010005', DATE_SUB(NOW(), INTERVAL 5 DAY), '红字发票', NOW(), NOW()),
(6, 'INV2026120006', '031001', 3, 3, '恒远精密制造有限公司', 'BLUE', 23584.91, 0.0600, 1415.09, 25000.00, DATE_FORMAT(CURDATE(), '%Y-%m'), 2, NULL, NULL, 'TB202612010006', DATE_SUB(NOW(), INTERVAL 2 DAY), '保险服务蓝票', NOW(), NOW()),
(7, 'INV2026120007', '031001', 16, 1, '天工建筑设计研究院', 'BLUE', 37735.85, 0.0600, 2264.15, 40000.00, DATE_FORMAT(CURDATE(), '%Y-%m'), 2, NULL, NULL, 'TB202612010007', DATE_SUB(NOW(), INTERVAL 2 DAY), '保险服务蓝票', NOW(), NOW()),
(8, 'INV2026110001', '031001', 7, 2, '华腾科技有限公司', 'BLUE', 14150.94, 0.0600, 849.06, 15000.00, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), 2, NULL, NULL, 'TB202611010001', DATE_SUB(NOW(), INTERVAL 33 DAY), '上月蓝票', NOW(), NOW()),
(9, 'INV2026110002', '031001', 8, 1, '云启信息技术股份有限公司', 'BLUE', 56603.77, 0.0600, 3396.23, 60000.00, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), 2, NULL, NULL, 'TB202611010002', DATE_SUB(NOW(), INTERVAL 26 DAY), '上月蓝票', NOW(), NOW()),
(10, 'INV2026110003', '031001', 9, 3, '恒远精密制造有限公司', 'BLUE', 18867.92, 0.0600, 1132.08, 20000.00, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), 2, NULL, NULL, 'TB202611010003', DATE_SUB(NOW(), INTERVAL 18 DAY), '上月蓝票', NOW(), NOW()),
(11, 'INV2026100001', '031001', 10, 2, '极目智能科技有限公司', 'BLUE', 9433.96, 0.0600, 566.04, 10000.00, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m'), 2, NULL, NULL, 'TB202610010001', DATE_SUB(NOW(), INTERVAL 62 DAY), '历史蓝票', NOW(), NOW()),
(12, 'INV2026100002', '031001', 11, 3, '山海新能源集团有限公司', 'EXEMPT', 50000.00, 0.0000, 0.00, 50000.00, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m'), 2, NULL, NULL, 'TB202610010002', DATE_SUB(NOW(), INTERVAL 55 DAY), '农险免税', NOW(), NOW()),
(13, 'INV2026090001', '031001', 12, 1, '澄明医疗器械有限公司', 'BLUE', 28301.89, 0.0600, 1698.11, 30000.00, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 3 MONTH), '%Y-%m'), 2, NULL, NULL, 'TB202609010001', DATE_SUB(NOW(), INTERVAL 92 DAY), '历史蓝票', NOW(), NOW()),
(14, 'INV2026080001', '031001', 13, 2, '漫游文旅集团有限公司', 'BLUE', 20754.72, 0.0600, 1245.28, 22000.00, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 4 MONTH), '%Y-%m'), 2, NULL, NULL, 'TB202608010001', DATE_SUB(NOW(), INTERVAL 122 DAY), '历史蓝票', NOW(), NOW()),
(15, 'INV2026070001', '031001', 14, 3, '新程汽车零部件股份有限公司', 'BLUE', 15094.34, 0.0600, 905.66, 16000.00, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 5 MONTH), '%Y-%m'), 2, NULL, NULL, 'TB202607010001', DATE_SUB(NOW(), INTERVAL 152 DAY), '历史蓝票', NOW(), NOW());

INSERT IGNORE INTO input_invoice (id, invoice_code, invoice_no, supplier_name, supplier_tax_no, invoice_type, category, amount, tax_rate, tax_amount, total_amount, invoice_date, tax_period, deductible_flag, verify_status, status, source, remark, create_time, update_time) VALUES
(1, '031001', '2026120001', '华信保险代理有限公司', '91310000MA2A100001', 'SPECIAL', '手续费佣金', 20000.00, 0.0600, 1200.00, 21200.00, DATE_SUB(CURDATE(), INTERVAL 6 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '代理手续费', NOW(), NOW()),
(2, '031001', '2026120002', '安驰汽车维修有限公司', '91310000MA2A100002', 'SPECIAL', '车险维修', 8000.00, 0.1300, 1040.00, 9040.00, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '车险理赔维修', NOW(), NOW()),
(3, '031001', '2026120003', '路安道路救援有限公司', '91310000MA2A100003', 'SPECIAL', '救援服务', 3000.00, 0.0600, 180.00, 3180.00, DATE_SUB(CURDATE(), INTERVAL 4 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '道路救援', NOW(), NOW()),
(4, '031001', '2026120004', '中衡保险公估有限公司', '91310000MA2A100004', 'SPECIAL', '公估费', 5000.00, 0.0600, 300.00, 5300.00, DATE_SUB(CURDATE(), INTERVAL 3 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '理赔公估', NOW(), NOW()),
(5, '031001', '2026120005', '张江科技园物业有限公司', '91310000MA2A100005', 'SPECIAL', '房租', 30000.00, 0.0900, 2700.00, 32700.00, DATE_SUB(CURDATE(), INTERVAL 7 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '办公场地租金', NOW(), NOW()),
(6, '031001', '2026120006', '云盾信息技术有限公司', '91310000MA2A100006', 'SPECIAL', 'IT服务', 12000.00, 0.0600, 720.00, 12720.00, DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 1, 'UNVERIFIED', 1, 'MANUAL', '系统运维服务', NOW(), NOW()),
(7, '031001', '2026120007', '星火广告传媒有限公司', '91310000MA2A100007', 'SPECIAL', '广告费', 15000.00, 0.0600, 900.00, 15900.00, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '品牌广告投放', NOW(), NOW()),
(8, '031001', '2026120008', '德勤管理咨询有限公司', '91310000MA2A100008', 'SPECIAL', '咨询费', 10000.00, 0.0600, 600.00, 10600.00, DATE_SUB(CURDATE(), INTERVAL 6 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 1, 'VERIFIED', 3, 'MANUAL', '税务咨询，已作免税项目转出', NOW(), NOW()),
(9, '031001', '2026120009', '得力办公用品有限公司', '91310000MA2A100009', 'SPECIAL', '办公用品', 2000.00, 0.1300, 260.00, 2260.00, DATE_SUB(CURDATE(), INTERVAL 1 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 1, 'UNVERIFIED', 1, 'MANUAL', '办公用品采购', NOW(), NOW()),
(10, '031001', '2026120010', '异常供应商有限公司', '91310000MA2A100010', 'SPECIAL', '其他', 4000.00, 0.0600, 240.00, 4240.00, DATE_SUB(CURDATE(), INTERVAL 4 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 0, 'FAILED', 4, 'MANUAL', '查验失败，待核实', NOW(), NOW()),
(11, '031001', '2026120011', '国网上海市电力公司', '91310000MA2A100011', 'SPECIAL', '水电费', 6000.00, 0.1300, 780.00, 6780.00, DATE_SUB(CURDATE(), INTERVAL 3 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '办公用电', NOW(), NOW()),
(12, '031001', '2026120012', '顺丰运输有限公司', '91310000MA2A100012', 'SPECIAL', '运输费', 5000.00, 0.0900, 450.00, 5450.00, DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), 1, 'VERIFIED', 1, 'MANUAL', '单证寄送', NOW(), NOW()),
(13, '031001', '2026110001', '华信保险代理有限公司', '91310000MA2A100001', 'SPECIAL', '手续费佣金', 18000.00, 0.0600, 1080.00, 19080.00, DATE_SUB(CURDATE(), INTERVAL 36 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '上月代理手续费', NOW(), NOW()),
(14, '031001', '2026110002', '安驰汽车维修有限公司', '91310000MA2A100002', 'SPECIAL', '车险维修', 12000.00, 0.1300, 1560.00, 13560.00, DATE_SUB(CURDATE(), INTERVAL 33 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '上月维修', NOW(), NOW()),
(15, '031001', '2026110003', '张江科技园物业有限公司', '91310000MA2A100005', 'SPECIAL', '房租', 30000.00, 0.0900, 2700.00, 32700.00, DATE_SUB(CURDATE(), INTERVAL 37 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '上月房租', NOW(), NOW()),
(16, '031001', '2026110004', '路安道路救援有限公司', '91310000MA2A100003', 'SPECIAL', '救援服务', 4000.00, 0.0600, 240.00, 4240.00, DATE_SUB(CURDATE(), INTERVAL 32 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '上月救援', NOW(), NOW()),
(17, '031001', '2026110005', '德勤管理咨询有限公司', '91310000MA2A100008', 'SPECIAL', '咨询费', 8000.00, 0.0600, 480.00, 8480.00, DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), 1, 'VERIFIED', 3, 'MANUAL', '上月咨询，已转出', NOW(), NOW()),
(18, '031001', '2026100001', '华信保险代理有限公司', '91310000MA2A100001', 'SPECIAL', '手续费佣金', 15000.00, 0.0600, 900.00, 15900.00, DATE_SUB(CURDATE(), INTERVAL 66 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '历史代理手续费', NOW(), NOW()),
(19, '031001', '2026100002', '张江科技园物业有限公司', '91310000MA2A100005', 'SPECIAL', '房租', 30000.00, 0.0900, 2700.00, 32700.00, DATE_SUB(CURDATE(), INTERVAL 67 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '历史房租', NOW(), NOW()),
(20, '031001', '2026100003', '安驰汽车维修有限公司', '91310000MA2A100002', 'SPECIAL', '车险维修', 5000.00, 0.1300, 650.00, 5650.00, DATE_SUB(CURDATE(), INTERVAL 64 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '历史维修', NOW(), NOW()),
(21, '031001', '2026090001', '星火广告传媒有限公司', '91310000MA2A100007', 'SPECIAL', '广告费', 10000.00, 0.0600, 600.00, 10600.00, DATE_SUB(CURDATE(), INTERVAL 96 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 3 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '历史广告', NOW(), NOW()),
(22, '031001', '2026090002', '张江科技园物业有限公司', '91310000MA2A100005', 'SPECIAL', '房租', 30000.00, 0.0900, 2700.00, 32700.00, DATE_SUB(CURDATE(), INTERVAL 98 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 3 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '历史房租', NOW(), NOW()),
(23, '031001', '2026080001', '华信保险代理有限公司', '91310000MA2A100001', 'SPECIAL', '手续费佣金', 12000.00, 0.0600, 720.00, 12720.00, DATE_SUB(CURDATE(), INTERVAL 126 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 4 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '历史代理', NOW(), NOW()),
(24, '031001', '2026080002', '安驰汽车维修有限公司', '91310000MA2A100002', 'SPECIAL', '车险维修', 6000.00, 0.1300, 780.00, 6780.00, DATE_SUB(CURDATE(), INTERVAL 124 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 4 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '历史维修', NOW(), NOW()),
(25, '031001', '2026070001', '张江科技园物业有限公司', '91310000MA2A100005', 'SPECIAL', '房租', 30000.00, 0.0900, 2700.00, 32700.00, DATE_SUB(CURDATE(), INTERVAL 158 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 5 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '历史房租', NOW(), NOW()),
(26, '031001', '2026070002', '华信保险代理有限公司', '91310000MA2A100001', 'SPECIAL', '手续费佣金', 10000.00, 0.0600, 600.00, 10600.00, DATE_SUB(CURDATE(), INTERVAL 156 DAY), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 5 MONTH), '%Y-%m'), 1, 'VERIFIED', 2, 'MANUAL', '历史代理', NOW(), NOW());

INSERT IGNORE INTO input_transfer (id, tax_period, source, source_bill_no, input_invoice_id, invoice_no, reason_code, reason_name, transfer_amount, exempt_sales, total_sales, undivided_input_tax, ratio, status, external_id, idempotency_key, version, error_msg, remark, create_time, update_time) VALUES
(1, DATE_FORMAT(CURDATE(), '%Y-%m'), 'FEE_CONTROL', 'BX2026120008', 8, '2026120008', 'EXEMPT_PROJECT', '免税项目用', 600.00, NULL, NULL, NULL, NULL, 4, 'FEE-202612-001#0', 'FEE-202612-001#0', 1, NULL, '咨询费直接用于免税项目', NOW(), NOW()),
(2, DATE_FORMAT(CURDATE(), '%Y-%m'), 'FEE_CONTROL', 'BX2026120005', 5, '2026120005', 'COLLECTIVE_WELFARE', '集体福利', 450.00, NULL, NULL, NULL, NULL, 4, 'FEE-202612-002#0', 'FEE-202612-002#0', 1, NULL, '部分场地用于员工福利', NOW(), NOW()),
(3, DATE_FORMAT(CURDATE(), '%Y-%m'), 'FEE_CONTROL', 'BX2026120009', 9, '2026120009', 'PERSONAL_CONSUMPTION', '个人消费', 260.00, NULL, NULL, NULL, NULL, 3, 'FEE-202612-003#0', 'FEE-202612-003#0', 1, '发票尚未查验，不允许转出', '办公用品个人消费部分', NOW(), NOW()),
(4, DATE_FORMAT(CURDATE(), '%Y-%m'), 'PAYMENT', CONCAT('PAY-', DATE_FORMAT(CURDATE(), '%Y-%m')), NULL, NULL, 'UNDIVIDED_EXEMPT', '免税项目无法划分', 4000.00, 80000.00, 200000.00, 10000.00, 0.4000, 4, 'PAY-202612-001', 'PAY-202612-001', 1, NULL, '收付费系统按免税销售额占比计算', NOW(), NOW()),
(5, DATE_FORMAT(CURDATE(), '%Y-%m'), 'MANUAL', 'MANUAL-001', 11, '2026120011', 'ABNORMAL_LOSS', '非正常损失', 180.00, NULL, NULL, NULL, NULL, 2, 'MANUAL-202612-001', 'MANUAL-202612-001', 1, NULL, '办公用电非正常损失部分', NOW(), NOW()),
(6, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), 'FEE_CONTROL', 'BX2026110005', 17, '2026110005', 'EXEMPT_PROJECT', '免税项目用', 480.00, NULL, NULL, NULL, NULL, 4, 'FEE-202611-001#0', 'FEE-202611-001#0', 1, NULL, '上月咨询费转出', NOW(), NOW()),
(7, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), 'PAYMENT', CONCAT('PAY-', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m')), NULL, NULL, 'UNDIVIDED_EXEMPT', '免税项目无法划分', 1666.67, 50000.00, 180000.00, 6000.00, 0.2778, 4, 'PAY-202611-001', 'PAY-202611-001', 1, NULL, '上月按比例转出', NOW(), NOW());

INSERT IGNORE INTO tax_return (id, tax_period, org_id, output_tax, input_tax, transfer_out, opening_credit, deductible_input, payable_tax, surcharge, total_payable, credit_forward, status, tax_bureau_no, submitted_at, paid_at, voucher_no, remark, create_time, update_time) VALUES
(1, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m'), 1, 566.04, 4250.00, 0.00, 0.00, 4250.00, 0.00, 0.00, 0.00, 3683.96, 4, 'RET202610001', DATE_SUB(NOW(), INTERVAL 65 DAY), DATE_SUB(NOW(), INTERVAL 64 DAY), 'PAY202610001', '进项大于销项，形成留抵', NOW(), NOW()),
(2, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), 1, 5377.37, 6060.00, 2146.67, 3683.96, 3913.33, 0.00, 0.00, 0.00, 2219.92, 4, 'RET202611001', DATE_SUB(NOW(), INTERVAL 35 DAY), DATE_SUB(NOW(), INTERVAL 34 DAY), 'PAY202611001', '结转留抵', NOW(), NOW());

INSERT IGNORE INTO integration_log (id, channel, direction, action, source_system, external_id, idempotency_key, request_body, response_body, status, error_msg, create_time) VALUES
(1, 'TAX_BUREAU', 'OUT', 'ISSUE_INVOICE', 'VAT_MANAGEMENT', 'INV2026120001', NULL,
 '{"invoiceNo":"INV2026120001","buyerName":"华腾科技有限公司","totalAmount":12000.00,"invoiceType":"BLUE"}',
 '{"success":true,"serial":"TB202612010001","message":"税局开票成功（模拟）"}', 'SUCCESS', NULL, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(2, 'FEE_CONTROL', 'IN', 'INPUT_TRANSFER', 'FEE_CONTROL', 'FEE-202612-001#0', 'FEE-202612-001',
 '{"items":[{"invoiceNo":"2026120008","transferAmount":600.00,"reasonCode":"EXEMPT_PROJECT"}]}',
 '{"successCount":1,"failedCount":0}', 'SUCCESS', NULL, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 'PAYMENT', 'IN', 'UNDIVIDED_TRANSFER', 'PAYMENT', 'PAY-202612-001', 'PAY-202612-001',
 '{"taxPeriod":"2026-12","exemptSales":80000,"totalSales":200000,"undividedInputTax":10000,"transferAmount":4000}',
 '{"status":2,"transferAmount":4000.00}', 'SUCCESS', NULL, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 'TAX_BUREAU', 'OUT', 'VERIFY_INVOICE', 'VAT_MANAGEMENT', '2026120002', NULL,
 '{"invoiceNo":"2026120002","totalAmount":9040.00}',
 '{"success":true,"status":"VERIFIED","message":"查验一致（模拟）"}', 'SUCCESS', NULL, DATE_SUB(NOW(), INTERVAL 4 DAY));

UPDATE sys_role
SET perms = CONCAT(perms, ' vat:source:list vat:source:import vat:source:transform vat:batch:list vat:batch:run')
WHERE code = 'taxmanager' AND perms NOT LIKE '%vat:source:list%';

UPDATE sys_role
SET perms = CONCAT(perms, ' vat:source:list vat:source:import vat:source:transform vat:batch:list vat:batch:run')
WHERE code = 'taxops' AND perms NOT LIKE '%vat:source:list%';

INSERT IGNORE INTO tax_form_template (id, form_code, form_name, form_type, version, effective_from, effective_to, status, description, create_time, update_time) VALUES
(1, 'VAT_MAIN_2026', '增值税纳税申报表（一般纳税人适用）', 'MAIN', '2026.1', '2026-01-01', NULL, 1, '主表，汇总销售额、销项、进项、转出、留抵与应纳税额', NOW(), NOW()),
(2, 'VAT_S1_2026', '附列资料（一）本期销售情况明细', 'SCHEDULE', '2026.1', '2026-01-01', NULL, 1, '按税率与免税项目拆分销售额和销项税额', NOW(), NOW()),
(3, 'VAT_S2_2026', '附列资料（二）本期进项税额明细', 'SCHEDULE', '2026.1', '2026-01-01', NULL, 1, '进项抵扣凭证与进项税额转出明细', NOW(), NOW()),
(4, 'VAT_S4_2026', '附列资料（四）税额抵减情况表', 'SCHEDULE', '2026.1', '2026-01-01', NULL, 1, '税控设备、预缴税款与加计抵减', NOW(), NOW()),
(5, 'VAT_EXEMPT_2026', '增值税减免税申报明细表', 'SCHEDULE', '2026.1', '2026-01-01', NULL, 1, '农险、出口货物保险等免税项目', NOW(), NOW()),
(6, 'VAT_SURTAX_2026', '附加税费申报表', 'SCHEDULE', '2026.1', '2026-01-01', NULL, 1, '城建税、教育费附加、地方教育附加', NOW(), NOW());

INSERT IGNORE INTO tax_form_line (id, template_id, line_code, parent_code, line_name, line_type, sort_no, data_source, remark) VALUES
(1, 1, 'M01', NULL, '销售额合计', 'NUMBER', 1, 'MAIN_SALES_NET', '按不含税销售额'),
(2, 1, 'M02', NULL, '销项税额', 'NUMBER', 2, 'MAIN_OUTPUT_TAX', ''),
(3, 1, 'M03', NULL, '进项税额', 'NUMBER', 3, 'MAIN_INPUT_TAX', ''),
(4, 1, 'M04', NULL, '进项税额转出', 'NUMBER', 4, 'MAIN_TRANSFER_OUT', ''),
(5, 1, 'M05', NULL, '上期留抵税额', 'NUMBER', 5, 'MAIN_OPENING_CREDIT', ''),
(6, 1, 'M06', NULL, '本期可抵扣进项', 'NUMBER', 6, 'MAIN_DEDUCTIBLE_INPUT', ''),
(7, 1, 'M07', NULL, '本期应纳税额', 'NUMBER', 7, 'MAIN_PAYABLE', ''),
(8, 1, 'M08', NULL, '附加税费', 'NUMBER', 8, 'MAIN_SURCHARGE', ''),
(9, 1, 'M09', NULL, '本期应缴合计', 'NUMBER', 9, 'MAIN_TOTAL_PAYABLE', ''),
(10, 1, 'M10', NULL, '期末留抵税额', 'NUMBER', 10, 'MAIN_CREDIT_FORWARD', ''),
(11, 2, 'S1_01', NULL, '6%应税服务销售额', 'NUMBER', 1, 'S1_SALES_6_NET', '保险服务'),
(12, 2, 'S1_02', NULL, '6%销项税额', 'NUMBER', 2, 'S1_SALES_6_TAX', ''),
(13, 2, 'S1_03', NULL, '免税销售额', 'NUMBER', 3, 'S1_SALES_EXEMPT', '农险、出口货物保险'),
(14, 2, 'S1_04', NULL, '红字发票销售额', 'NUMBER', 4, 'S1_SALES_RED_NET', '负数'),
(15, 2, 'S1_05', NULL, '红字发票税额', 'NUMBER', 5, 'S1_SALES_RED_TAX', '负数'),
(16, 2, 'S1_06', NULL, '销售额合计', 'NUMBER', 6, 'S1_TOTAL_NET', ''),
(17, 2, 'S1_07', NULL, '销项税额合计', 'NUMBER', 7, 'S1_TOTAL_TAX', ''),
(18, 3, 'S2_01', NULL, '认证相符增值税专用发票税额', 'NUMBER', 1, 'S2_INPUT_SPECIAL', ''),
(19, 3, 'S2_02', NULL, '海关缴款书税额', 'NUMBER', 2, 'S2_INPUT_CUSTOMS', ''),
(20, 3, 'S2_03', NULL, '其他抵扣凭证税额', 'NUMBER', 3, 'S2_INPUT_OTHER', ''),
(21, 3, 'S2_04', NULL, '进项税额合计', 'NUMBER', 4, 'S2_INPUT_TOTAL', ''),
(22, 3, 'S2_05', NULL, '免税项目用转出', 'NUMBER', 5, 'S2_TRANSFER_EXEMPT', ''),
(23, 3, 'S2_06', NULL, '集体福利个人消费转出', 'NUMBER', 6, 'S2_TRANSFER_WELFARE', ''),
(24, 3, 'S2_07', NULL, '非正常损失转出', 'NUMBER', 7, 'S2_TRANSFER_ABNORMAL', ''),
(25, 3, 'S2_08', NULL, '简易计税项目用转出', 'NUMBER', 8, 'S2_TRANSFER_SIMPLE', ''),
(26, 3, 'S2_09', NULL, '其他转出', 'NUMBER', 9, 'S2_TRANSFER_OTHER', ''),
(27, 3, 'S2_10', NULL, '转出合计', 'NUMBER', 10, 'S2_TRANSFER_TOTAL', ''),
(28, 4, 'S4_01', NULL, '税控设备抵减', 'NUMBER', 1, 'S4_TAX_DEVICE', ''),
(29, 4, 'S4_02', NULL, '预缴税款', 'NUMBER', 2, 'S4_PREPAID', ''),
(30, 4, 'S4_03', NULL, '加计抵减', 'NUMBER', 3, 'S4_ADDITIONAL', ''),
(31, 4, 'S4_04', NULL, '抵减合计', 'NUMBER', 4, 'S4_TOTAL', ''),
(32, 5, 'E01', NULL, '农险免税销售额', 'NUMBER', 1, 'E_EXEMPT_AGRI', '种植业、养殖业保险'),
(33, 5, 'E02', NULL, '出口货物保险免税销售额', 'NUMBER', 2, 'E_EXEMPT_EXPORT', ''),
(34, 5, 'E03', NULL, '其他免税销售额', 'NUMBER', 3, 'E_EXEMPT_OTHER', ''),
(35, 5, 'E04', NULL, '免税销售额合计', 'NUMBER', 4, 'E_EXEMPT_TOTAL', ''),
(36, 6, 'T01', NULL, '计税依据', 'NUMBER', 1, 'T_SURTAX_BASE', '本期应纳税额'),
(37, 6, 'T02', NULL, '城市维护建设税（7%）', 'NUMBER', 2, 'T_CITY_TAX', ''),
(38, 6, 'T03', NULL, '教育费附加（3%）', 'NUMBER', 3, 'T_EDU_SURCHARGE', ''),
(39, 6, 'T04', NULL, '地方教育附加（2%）', 'NUMBER', 4, 'T_LOCAL_EDU', ''),
(40, 6, 'T05', NULL, '附加税费合计', 'NUMBER', 5, 'T_SURTAX_TOTAL', '');

INSERT IGNORE INTO cfg_rule (id, rule_code, rule_name, rule_type, condition_json, action_json, priority, effective_from, effective_to, status, version, description, create_time, update_time) VALUES
(1, 'EXEMPT_AGRI', '农险免税规则', 'EXEMPTION', '{"insuranceType":"农险"}', '{"exempt":true,"taxCode":"0000000","reason":"农业保险免征增值税"}', 10, '2026-01-01', NULL, 1, '2026.1', '种植业、养殖业保险免税', NOW(), NOW()),
(2, 'EXEMPT_EXPORT', '出口货物保险免税规则', 'EXEMPTION', '{"insuranceType":"出口险"}', '{"exempt":true,"taxCode":"0000000","reason":"为出口货物提供的保险服务免征增值税"}', 10, '2026-01-01', NULL, 1, '2026.1', '出口货物运输保险免税', NOW(), NOW()),
(3, 'TAX_OBLIGATION_PREMIUM', '保费收入纳税义务时点', 'TAX_OBLIGATION', '{"bizType":"PREMIUM"}', '{"timing":"收到保费或先开具发票"}', 100, '2026-01-01', NULL, 1, '2026.1', '保险服务纳税义务时点', NOW(), NOW()),
(4, 'INPUT_TRANSFER_UNDIVIDED', '无法划分进项按免税销售额占比', 'INPUT_TRANSFER', '{"source":"PAYMENT"}', '{"formula":"undividedInputTax*exemptSales/totalSales"}', 100, '2026-01-01', NULL, 1, '2026.1', '收付费系统比例转出规则', NOW(), NOW()),
(5, 'SURTAX_RATE', '附加税费率', 'SURTAX', '{"region":"市区"}', '{"city":0.07,"edu":0.03,"localEdu":0.02}', 100, '2026-01-01', NULL, 1, '2026.1', '城建税与教育费附加', NOW(), NOW());

INSERT IGNORE INTO cfg_mapping (id, mapping_type, source_code, source_name, target_code, target_name, rate, priority, status, effective_from, effective_to, remark, create_time, update_time) VALUES
(1, 'PRODUCT_TAX_CODE', '车险', '商业车险', '3060101', '保险服务', 0.0600, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(2, 'PRODUCT_TAX_CODE', '企财险', '企业财产险', '3060101', '保险服务', 0.0600, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(3, 'PRODUCT_TAX_CODE', '责任险', '责任保险', '3060101', '保险服务', 0.0600, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(4, 'PRODUCT_TAX_CODE', '货运险', '货物运输险', '3060101', '保险服务', 0.0600, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(5, 'PRODUCT_TAX_CODE', '农险', '农业保险', '0000000', '免税项目', 0.0000, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(6, 'PRODUCT_TAX_CODE', '出口险', '出口货物保险', '0000000', '免税项目', 0.0000, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(7, 'EXPENSE_CATEGORY', '手续费佣金', '保险代理手续费', '3060201', '保险代理服务', 0.0600, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(8, 'EXPENSE_CATEGORY', '车险维修', '车辆维修', '1040101', '修理修配劳务', 0.1300, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(9, 'EXPENSE_CATEGORY', '救援服务', '道路救援', '3040401', '救援服务', 0.0600, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(10, 'EXPENSE_CATEGORY', '公估费', '保险公估', '3040601', '公估咨询服务', 0.0600, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(11, 'EXPENSE_CATEGORY', '房租', '办公场地租赁', '3040301', '不动产经营租赁', 0.0900, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(12, 'EXPENSE_CATEGORY', 'IT服务', '信息技术服务', '3040201', '信息技术服务', 0.0600, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(13, 'EXPENSE_CATEGORY', '广告费', '广告服务', '3040302', '广告服务', 0.0600, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(14, 'EXPENSE_CATEGORY', '咨询费', '咨询服务', '3040303', '咨询服务', 0.0600, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(15, 'EXPENSE_CATEGORY', '运输费', '货物运输', '3010101', '交通运输服务', 0.0900, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(16, 'REASON_RETURN_LINE', 'EXEMPT_PROJECT', '免税项目用', 'S2_05', '免税项目用转出', NULL, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(17, 'REASON_RETURN_LINE', 'COLLECTIVE_WELFARE', '集体福利', 'S2_06', '集体福利个人消费转出', NULL, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(18, 'REASON_RETURN_LINE', 'PERSONAL_CONSUMPTION', '个人消费', 'S2_06', '集体福利个人消费转出', NULL, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(19, 'REASON_RETURN_LINE', 'ABNORMAL_LOSS', '非正常损失', 'S2_07', '非正常损失转出', NULL, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(20, 'REASON_RETURN_LINE', 'SIMPLE_TAX', '简易计税项目用', 'S2_08', '简易计税项目用转出', NULL, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(21, 'REASON_RETURN_LINE', 'OTHER', '其他', 'S2_09', '其他转出', NULL, 10, 1, '2026-01-01', NULL, '', NOW(), NOW()),
(22, 'REASON_RETURN_LINE', 'UNDIVIDED_EXEMPT', '免税项目无法划分', 'S2_05', '免税项目用转出', NULL, 10, 1, '2026-01-01', NULL, '', NOW(), NOW());

INSERT INTO cfg_tax_calendar (tax_period, period_start, period_end, filing_deadline, payment_deadline, status, remark, create_time, update_time) VALUES
(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m'), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m-01'), LAST_DAY(DATE_SUB(CURDATE(), INTERVAL 2 MONTH)), DATE_ADD(LAST_DAY(DATE_SUB(CURDATE(), INTERVAL 2 MONTH)), INTERVAL 15 DAY), DATE_ADD(LAST_DAY(DATE_SUB(CURDATE(), INTERVAL 2 MONTH)), INTERVAL 15 DAY), 'CLOSED', '历史税期', NOW(), NOW()),
(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m'), DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m-01'), LAST_DAY(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), DATE_ADD(LAST_DAY(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), INTERVAL 15 DAY), DATE_ADD(LAST_DAY(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), INTERVAL 15 DAY), 'CLOSED', '已申报税期', NOW(), NOW()),
(DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_FORMAT(CURDATE(), '%Y-%m-01'), LAST_DAY(CURDATE()), DATE_ADD(LAST_DAY(CURDATE()), INTERVAL 15 DAY), DATE_ADD(LAST_DAY(CURDATE()), INTERVAL 15 DAY), 'OPEN', '当前开放税期', NOW(), NOW())
ON DUPLICATE KEY UPDATE period_start = VALUES(period_start), period_end = VALUES(period_end),
    filing_deadline = VALUES(filing_deadline), payment_deadline = VALUES(payment_deadline),
    status = VALUES(status), remark = VALUES(remark), update_time = NOW();

INSERT IGNORE INTO cfg_channel (id, channel_code, channel_name, channel_type, mode, endpoint, cert_alias, timeout_ms, status, remark, create_time, update_time) VALUES
(1, 'TAX_BUREAU_MOCK', 'Mock 税局通道', 'TAX_BUREAU', 'mock', '', 'demo', 30000, 1, '联调用模拟通道', NOW(), NOW()),
(2, 'LEQI', '乐企直连', 'INVOICE_PLATFORM', 'leqi', 'https://open.leqi.example', 'prod', 30000, 0, '生产接入需乐企准入', NOW(), NOW()),
(3, 'ETAX', '电子税务局', 'TAX_BUREAU', 'etax', '', 'prod', 30000, 0, '按省份接入', NOW(), NOW());

INSERT IGNORE INTO cfg_org_consolidation (id, org_id, parent_id, consolidation_type, prepay_rate, share_ratio, status, remark, create_time, update_time) VALUES
(1, 1, NULL, 'HQ', 0.0000, 1.0000, 1, '总公司汇总纳税', NOW(), NOW()),
(2, 2, 1, 'BRANCH', 0.0100, 0.3000, 1, '上海分公司就地预缴', NOW(), NOW()),
(3, 3, 1, 'BRANCH', 0.0100, 0.3000, 1, '广东分公司就地预缴', NOW(), NOW());

INSERT IGNORE INTO batch_job (id, job_code, job_name, job_group, cron_expr, enabled, status, last_run_time, next_run_time, last_result, last_message, params_json, create_time, update_time) VALUES
(1, 'SOURCE_TRANSFORM', '源系统事件转换', '数据接入', '0 */5 * * * *', 0, 'IDLE', NULL, NULL, NULL, '将 src_event 转换为保单、进项发票或开票请求', '{}', NOW(), NOW()),
(2, 'INVOICE_ISSUE', '待开票请求批量开具', '销项', '0 */10 * * * *', 0, 'IDLE', NULL, NULL, NULL, '处理 invoice_request 中的待开票请求', '{}', NOW(), NOW()),
(3, 'INPUT_VERIFY', '进项发票批量查验', '进项', '0 */15 * * * *', 0, 'IDLE', NULL, NULL, NULL, '批量查验未查验进项发票', '{}', NOW(), NOW()),
(4, 'INPUT_CERTIFY', '进项发票批量认证', '进项', '0 */20 * * * *', 0, 'IDLE', NULL, NULL, NULL, '批量认证已查验进项发票', '{}', NOW(), NOW()),
(5, 'TRANSFER_VALIDATE', '进项转出批量校验', '进项', '0 */30 * * * *', 0, 'IDLE', NULL, NULL, NULL, '校验已接收转出记录', '{}', NOW(), NOW()),
(6, 'RETURN_GENERATE', '申报表生成', '申报', '0 0 2 1 * *', 0, 'IDLE', NULL, NULL, NULL, '按税期生成主表与附表', '{"taxPeriod":""}', NOW(), NOW()),
(7, 'RECON', '申报对账扫描', '对账', '0 0 3 * * *', 0, 'IDLE', NULL, NULL, NULL, '执行销项/进项/转出/申报表勾稽', '{"taxPeriod":""}', NOW(), NOW()),
(8, 'ARCHIVE', '数据归档扫描', '运行管理', '0 0 4 1 * *', 0, 'IDLE', NULL, NULL, NULL, '扫描可归档发票与申报表', '{}', NOW(), NOW());

INSERT IGNORE INTO src_event (id, source_system, event_type, source_event_id, business_no, policy_no, org_id, party_name, product_name, insurance_type, category, amount, tax_rate, tax_amount, event_date, tax_period, payload_json, batch_no, status, error_msg, create_time, update_time) VALUES
(1, 'CORE', 'POLICY_NEW', 'CORE-202612-101', 'P202612101', 'P202612101', 1, '星海智能制造有限公司', '企业财产一切险', '企财险', NULL, 52000.00, 0.0600, 2943.40, DATE_SUB(CURDATE(), INTERVAL 1 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), '{"source":"core","scene":"new-policy"}', NULL, 'RECEIVED', NULL, NOW(), NOW()),
(2, 'PAYMENT', 'PREMIUM_RECEIPT', 'PAY-202612-101', 'REC202612101', 'P202612006', 3, '蓝湾生物医药股份有限公司', '货物运输险', '货运险', NULL, 8000.00, 0.0600, 452.83, DATE_SUB(CURDATE(), INTERVAL 1 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), '{"source":"payment","scene":"premium-receipt"}', NULL, 'RECEIVED', NULL, NOW(), NOW()),
(3, 'CLAIMS', 'CLAIM_PAYMENT', 'CLAIM-202612-101', 'CLM202612101', NULL, 2, '安驰汽车维修有限公司', NULL, NULL, '车险维修', 6000.00, 0.1300, 780.00, DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), '{"source":"claims","scene":"claim-payment"}', NULL, 'RECEIVED', NULL, NOW(), NOW()),
(4, 'COMMISSION', 'COMMISSION_SETTLEMENT', 'COMM-202612-101', 'COM202612101', NULL, 1, '华信保险代理有限公司', NULL, NULL, '手续费佣金', 12000.00, 0.0600, 720.00, DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_FORMAT(CURDATE(), '%Y-%m'), '{"source":"commission","scene":"commission-settlement"}', NULL, 'RECEIVED', NULL, NOW(), NOW());