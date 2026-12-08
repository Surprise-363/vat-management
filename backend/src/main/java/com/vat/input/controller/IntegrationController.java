package com.vat.input.controller;

import com.vat.common.BizException;
import com.vat.common.R;
import com.vat.input.entity.InputTransfer;
import com.vat.input.service.IntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/integration")
@RequiredArgsConstructor
public class IntegrationController {

    private final IntegrationService integrationService;

    @Value("${app.integration.key}")
    private String integrationKey;

    @PostMapping("/fee-control/transfers")
    public R<Map<String, Object>> feeControl(@RequestHeader(value = "X-Integration-Key", required = false) String key,
                                             @RequestBody IntegrationService.FeeControlReq req) {
        checkKey(key);
        return R.ok(integrationService.feeControl(req));
    }

    @PostMapping("/payment/transfers")
    public R<InputTransfer> payment(@RequestHeader(value = "X-Integration-Key", required = false) String key,
                                    @RequestBody IntegrationService.PaymentReq req) {
        checkKey(key);
        return R.ok(integrationService.payment(req));
    }

    private void checkKey(String key) {
        if (!integrationKey.equals(key)) {
            throw new BizException(401, "集成密钥无效");
        }
    }
}