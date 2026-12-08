package com.vat.init;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vat.system.entity.SysUser;
import com.vat.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        createUser("admin", "陈昊", 1L, "13800000001", "admin@vat.local");
        createUser("taxmanager", "林晓峰", 2L, "13800000002", "taxmanager@vat.local");
        createUser("taxops", "苏婉晴", 3L, "13800000003", "taxops@vat.local");
        log.info("VAT management initialized, default password: admin123");
    }

    private void createUser(String username, String nickname, Long roleId, String phone, String email) {
        if (userMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username)) > 0) {
            return;
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setNickname(nickname);
        user.setPassword(passwordEncoder.encode("admin123"));
        user.setRoleId(roleId);
        user.setPhone(phone);
        user.setEmail(email);
        user.setStatus(1);
        user.setRemark("系统初始化账号");
        userMapper.insert(user);
    }
}