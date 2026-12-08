package com.vat.batch.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vat.batch.entity.BatchJob;
import com.vat.batch.entity.BatchJobInstance;
import com.vat.batch.entity.BatchStepInstance;
import com.vat.batch.mapper.BatchJobInstanceMapper;
import com.vat.batch.mapper.BatchJobMapper;
import com.vat.batch.mapper.BatchStepInstanceMapper;
import com.vat.common.BizException;
import com.vat.common.PageResult;
import com.vat.filing.service.FilingService;
import com.vat.input.entity.InputInvoice;
import com.vat.input.entity.InputTransfer;
import com.vat.input.mapper.InputInvoiceMapper;
import com.vat.input.mapper.InputTransferMapper;
import com.vat.input.service.InputService;
import com.vat.source.service.InvoiceRequestService;
import com.vat.source.service.SourceTransformService;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class BatchJobService {

    private final BatchJobMapper jobMapper;
    private final BatchJobInstanceMapper instanceMapper;
    private final BatchStepInstanceMapper stepMapper;
    private final SourceTransformService sourceTransformService;
    private final InvoiceRequestService invoiceRequestService;
    private final InputInvoiceMapper inputInvoiceMapper;
    private final InputTransferMapper inputTransferMapper;
    private final InputService inputService;
    private final FilingService filingService;
    private final Set<String> running = ConcurrentHashMap.newKeySet();

    @Data
    public static class JobResult {
        private int total;
        private int success;
        private int fail;
        private String message;

        public static JobResult of(int total, int success, int fail, String message) {
            JobResult result = new JobResult();
            result.total = total;
            result.success = success;
            result.fail = fail;
            result.message = message;
            return result;
        }
    }

    @PostConstruct
    public void initNextRunTimes() {
        List<BatchJob> jobs = jobMapper.selectList(Wrappers.<BatchJob>lambdaQuery().eq(BatchJob::getEnabled, 1));
        for (BatchJob job : jobs) {
            if (job.getNextRunTime() == null) {
                job.setNextRunTime(nextRun(job));
                jobMapper.updateById(job);
            }
        }
    }

    public List<BatchJob> jobs() {
        return jobMapper.selectList(Wrappers.<BatchJob>lambdaQuery()
                .orderByAsc(BatchJob::getJobGroup).orderByAsc(BatchJob::getId));
    }

    public PageResult<BatchJobInstance> instances(long page, long size, String jobCode, String status) {
        var wrapper = Wrappers.<BatchJobInstance>lambdaQuery();
        if (StringUtils.hasText(jobCode)) {
            wrapper.eq(BatchJobInstance::getJobCode, jobCode);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(BatchJobInstance::getStatus, status);
        }
        wrapper.orderByDesc(BatchJobInstance::getId);
        Page<BatchJobInstance> result = instanceMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal());
    }

    public Map<String, Object> instanceDetail(Long id) {
        BatchJobInstance instance = instanceMapper.selectById(id);
        if (instance == null) {
            throw new BizException("批处理实例不存在");
        }
        List<BatchStepInstance> steps = stepMapper.selectList(Wrappers.<BatchStepInstance>lambdaQuery()
                .eq(BatchStepInstance::getInstanceId, id).orderByAsc(BatchStepInstance::getId));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("instance", instance);
        data.put("steps", steps);
        return data;
    }

    public BatchJob toggle(Long id, Integer enabled) {
        BatchJob job = jobMapper.selectById(id);
        if (job == null) {
            throw new BizException("作业不存在");
        }
        job.setEnabled(enabled == null || enabled == 0 ? 0 : 1);
        job.setNextRunTime(job.getEnabled() == 1 ? nextRun(job) : null);
        jobMapper.updateById(job);
        return job;
    }

    public BatchJobInstance run(String jobCode, String triggerType, Map<String, Object> params) {
        BatchJob job = jobMapper.selectOne(Wrappers.<BatchJob>lambdaQuery().eq(BatchJob::getJobCode, jobCode).last("limit 1"));
        if (job == null) {
            throw new BizException("作业不存在：" + jobCode);
        }
        if (!running.add(jobCode)) {
            throw new BizException("作业正在运行，请勿重复触发");
        }
        LocalDateTime start = LocalDateTime.now();
        BatchJobInstance instance = new BatchJobInstance();
        instance.setJobId(job.getId());
        instance.setJobCode(jobCode);
        instance.setBatchNo("B" + start.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1000)));
        instance.setTriggerType(triggerType == null ? "MANUAL" : triggerType);
        instance.setStatus("RUNNING");
        instance.setStartTime(start);
        instance.setTotalCount(0);
        instance.setSuccessCount(0);
        instance.setFailCount(0);
        instance.setParamsJson(String.valueOf(params == null ? Map.of() : params));
        instanceMapper.insert(instance);

        BatchStepInstance step = new BatchStepInstance();
        step.setInstanceId(instance.getId());
        step.setStepCode(jobCode);
        step.setStepName(job.getJobName());
        step.setStatus("RUNNING");
        step.setReadCount(0);
        step.setWriteCount(0);
        step.setSkipCount(0);
        step.setStartTime(start);
        stepMapper.insert(step);

        job.setStatus("RUNNING");
        jobMapper.updateById(job);

        try {
            JobResult result = execute(jobCode, params);
            String status = result.getFail() == 0 ? "SUCCESS" : result.getSuccess() > 0 ? "PARTIAL" : "FAILED";
            finish(instance, step, job, start, status, result.getTotal(), result.getSuccess(), result.getFail(), result.getMessage());
        } catch (Exception e) {
            log.error("Batch job {} failed", jobCode, e);
            finish(instance, step, job, start, "FAILED", 1, 0, 1, e.getMessage());
        } finally {
            running.remove(jobCode);
        }
        return instance;
    }

    public void runDueJobs() {
        LocalDateTime now = LocalDateTime.now();
        List<BatchJob> jobs = jobMapper.selectList(Wrappers.<BatchJob>lambdaQuery()
                .eq(BatchJob::getEnabled, 1)
                .le(BatchJob::getNextRunTime, now)
                .orderByAsc(BatchJob::getNextRunTime));
        for (BatchJob job : jobs) {
            try {
                run(job.getJobCode(), "CRON", Map.of());
            } catch (Exception e) {
                log.warn("Scheduled job {} skipped: {}", job.getJobCode(), e.getMessage());
            }
        }
    }

    private JobResult execute(String jobCode, Map<String, Object> params) {
        return switch (jobCode) {
            case "SOURCE_TRANSFORM" -> {
                SourceTransformService.TransformResult result = sourceTransformService.transformPending(intParam(params, "limit", 200));
                yield JobResult.of(result.getTotal(), result.getSuccess(), result.getFailed(),
                        "转换成功 " + result.getSuccess() + "，忽略 " + result.getIgnored() + "，失败 " + result.getFailed());
            }
            case "INVOICE_ISSUE" -> {
                Map<String, Object> result = invoiceRequestService.processPending(intParam(params, "limit", 100));
                yield JobResult.of(intValue(result.get("total")), intValue(result.get("success")),
                        intValue(result.get("failed")), "开票请求处理完成");
            }
            case "INPUT_VERIFY" -> verifyInputs(intParam(params, "limit", 50));
            case "INPUT_CERTIFY" -> certifyInputs(intParam(params, "limit", 50));
            case "TRANSFER_VALIDATE" -> validateTransfers(intParam(params, "limit", 50));
            case "RETURN_GENERATE" -> {
                String period = periodParam(params);
                var ret = filingService.generate(period, 1L);
                yield JobResult.of(1, 1, 0, "申报表已生成，应纳税额 " + ret.getPayableTax());
            }
            case "RECON" -> {
                String period = periodParam(params);
                Map<String, Object> recon = filingService.reconciliation(period);
                yield JobResult.of(1, 1, 0, "对账扫描完成，结论 " + recon.get("status"));
            }
            case "ARCHIVE" -> {
                String cutoff = YearMonth.now().minusMonths(12).toString();
                long count = inputInvoiceMapper.selectCount(Wrappers.<InputInvoice>lambdaQuery()
                        .lt(InputInvoice::getTaxPeriod, cutoff));
                yield JobResult.of((int) count, (int) count, 0,
                        "归档扫描完成，12 个月前进项发票 " + count + " 张");
            }
            default -> throw new IllegalArgumentException("未实现的作业：" + jobCode);
        };
    }

    private JobResult verifyInputs(int limit) {
        List<InputInvoice> invoices = inputInvoiceMapper.selectList(Wrappers.<InputInvoice>lambdaQuery()
                .eq(InputInvoice::getStatus, 1)
                .eq(InputInvoice::getVerifyStatus, "UNVERIFIED")
                .orderByAsc(InputInvoice::getId)
                .last("limit " + limit));
        AtomicInteger success = new AtomicInteger();
        AtomicInteger fail = new AtomicInteger();
        for (InputInvoice invoice : invoices) {
            try {
                inputService.verifyInvoice(invoice.getId());
                success.incrementAndGet();
            } catch (Exception e) {
                fail.incrementAndGet();
            }
        }
        return JobResult.of(invoices.size(), success.get(), fail.get(), "批量查验完成");
    }

    private JobResult certifyInputs(int limit) {
        List<InputInvoice> invoices = inputInvoiceMapper.selectList(Wrappers.<InputInvoice>lambdaQuery()
                .eq(InputInvoice::getStatus, 1)
                .eq(InputInvoice::getVerifyStatus, "VERIFIED")
                .orderByAsc(InputInvoice::getId)
                .last("limit " + limit));
        AtomicInteger success = new AtomicInteger();
        AtomicInteger fail = new AtomicInteger();
        for (InputInvoice invoice : invoices) {
            try {
                inputService.certifyInvoice(invoice.getId());
                success.incrementAndGet();
            } catch (Exception e) {
                fail.incrementAndGet();
            }
        }
        return JobResult.of(invoices.size(), success.get(), fail.get(), "批量认证完成");
    }

    private JobResult validateTransfers(int limit) {
        List<InputTransfer> transfers = inputTransferMapper.selectList(Wrappers.<InputTransfer>lambdaQuery()
                .eq(InputTransfer::getStatus, 1)
                .orderByAsc(InputTransfer::getId)
                .last("limit " + limit));
        int success = 0;
        int fail = 0;
        for (InputTransfer transfer : transfers) {
            if (transfer.getTransferAmount() != null && transfer.getTransferAmount().signum() > 0) {
                transfer.setStatus(2);
                transfer.setErrorMsg(null);
                success++;
            } else {
                transfer.setStatus(3);
                transfer.setErrorMsg("转出金额无效");
                fail++;
            }
            inputTransferMapper.updateById(transfer);
        }
        return JobResult.of(transfers.size(), success, fail, "转出校验完成");
    }

    private void finish(BatchJobInstance instance, BatchStepInstance step, BatchJob job, LocalDateTime start,
                        String status, int total, int success, int fail, String message) {
        LocalDateTime end = LocalDateTime.now();
        instance.setStatus(status);
        instance.setEndTime(end);
        instance.setDurationMs(Duration.between(start, end).toMillis());
        instance.setTotalCount(total);
        instance.setSuccessCount(success);
        instance.setFailCount(fail);
        instance.setMessage(truncate(message, 900));
        instanceMapper.updateById(instance);

        step.setStatus(status);
        step.setEndTime(end);
        step.setReadCount(total);
        step.setWriteCount(success);
        step.setSkipCount(fail);
        step.setMessage(truncate(message, 900));
        stepMapper.updateById(step);

        job.setStatus("IDLE");
        job.setLastRunTime(start);
        job.setLastResult(status);
        job.setLastMessage(truncate(message, 500));
        job.setNextRunTime(job.getEnabled() != null && job.getEnabled() == 1 ? nextRun(job) : null);
        jobMapper.updateById(job);
    }

    private LocalDateTime nextRun(BatchJob job) {
        if (job.getEnabled() == null || job.getEnabled() != 1 || !StringUtils.hasText(job.getCronExpr())) {
            return null;
        }
        try {
            return CronExpression.parse(job.getCronExpr()).next(LocalDateTime.now());
        } catch (Exception e) {
            return null;
        }
    }

    private String periodParam(Map<String, Object> params) {
        Object value = params == null ? null : params.get("taxPeriod");
        return value == null || !StringUtils.hasText(String.valueOf(value))
                ? YearMonth.now().toString() : String.valueOf(value);
    }

    private int intParam(Map<String, Object> params, String key, int def) {
        Object value = params == null ? null : params.get(key);
        if (value == null) {
            return def;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return def;
        }
    }

    private int intValue(Object value) {
        return value == null ? 0 : Integer.parseInt(String.valueOf(value));
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}