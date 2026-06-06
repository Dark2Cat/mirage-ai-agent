package com.mirage.aiagent.model;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class SysConfigServiceTest {


    @Resource
    private SysConfigService sysConfigService;

    @Test
    void testSelectByKey() {
        String key = "kb_initialized";
        SysConfigEntity entity = sysConfigService.getOne(new QueryWrapper<SysConfigEntity>().eq("key", key));
        assertNotNull(entity);
        log.info("entity: {}", entity);
    }
}