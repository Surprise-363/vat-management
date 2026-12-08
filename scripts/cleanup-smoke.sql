SET NAMES utf8mb4;

DELETE FROM sales_invoice
WHERE policy_id IN (SELECT id FROM ins_policy WHERE holder_name = '冒烟测试投保人');

DELETE FROM ins_policy WHERE holder_name = '冒烟测试投保人';

DELETE FROM input_transfer
WHERE idempotency_key LIKE 'SMOKE-%'
   OR idempotency_key LIKE 'TEST-%'
   OR remark LIKE '%冒烟测试%';

DELETE FROM input_invoice
WHERE invoice_code IN ('SMOKE', 'TEST001')
   OR supplier_name IN ('接口测试供应商', 'Test Supplier');

DELETE FROM tax_return WHERE tax_period = '2026-01';

DELETE FROM integration_log WHERE create_time > DATE_SUB(NOW(), INTERVAL 3 HOUR);