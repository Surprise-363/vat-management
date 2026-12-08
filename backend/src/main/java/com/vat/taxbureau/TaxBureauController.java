package com.vat.taxbureau;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vat.common.PageResult;
import com.vat.common.R;
import com.vat.input.entity.IntegrationLog;
import com.vat.input.mapper.IntegrationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/tax-bureau")
@RequiredArgsConstructor
public class TaxBureauController {

    private final TaxBureauGateway gateway;
    private final IntegrationLogMapper logMapper;

    @Value("${app.tax-bureau.mode}")
    private String mode;

    @Value("${app.tax-bureau.seller-name}")
    private String sellerName;

    @GetMapping("/status")
    @PreAuthorize("hasAuthority('vat:taxbureau:view')")
    public R<Map<String, Object>> status() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("mode", mode);
        data.put("gatewayMode", gateway.mode());
        data.put("sellerName", sellerName);
        data.put("description", "mock".equals(mode)
                ? "当前为模拟税局通道，用于联调开票、查验、申报与缴款；生产环境替换为乐企/电子税务局适配器。"
                : "已启用生产税局通道");
        data.put("successCount", logMapper.selectCount(Wrappers.<IntegrationLog>lambdaQuery()
                .eq(IntegrationLog::getChannel, "TAX_BUREAU").eq(IntegrationLog::getStatus, "SUCCESS")));
        data.put("failedCount", logMapper.selectCount(Wrappers.<IntegrationLog>lambdaQuery()
                .eq(IntegrationLog::getChannel, "TAX_BUREAU").eq(IntegrationLog::getStatus, "FAILED")));
        return R.ok(data);
    }

    @GetMapping("/logs")
    @PreAuthorize("hasAuthority('vat:taxbureau:view')")
    public R<PageResult<IntegrationLog>> logs(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size,
                                              @RequestParam(required = false) String channel,
                                              @RequestParam(required = false) String status) {
        LambdaQueryWrapper<IntegrationLog> wrapper = Wrappers.<IntegrationLog>lambdaQuery();
        if (StringUtils.hasText(channel)) {
            wrapper.eq(IntegrationLog::getChannel, channel);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(IntegrationLog::getStatus, status);
        }
        wrapper.orderByDesc(IntegrationLog::getId);
        Page<IntegrationLog> result = logMapper.selectPage(new Page<>(page, size), wrapper);
        return R.ok(PageResult.of(result.getRecords(), result.getTotal()));
    }
}