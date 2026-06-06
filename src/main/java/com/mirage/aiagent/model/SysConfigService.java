package com.mirage.aiagent.model;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @description: 系统配置业务层
 * @author: JOtiancheng
 * @date: 2026-06-05 22:00
 */
@Service
@RequiredArgsConstructor
public class SysConfigService extends ServiceImpl<SysConfigMapper, SysConfigEntity> {

    @Resource
    private SysConfigMapper sysConfigMapper;

    public SysConfigEntity getByKey(String key) {
        return sysConfigMapper.selectById(key);

    }
}
