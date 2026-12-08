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