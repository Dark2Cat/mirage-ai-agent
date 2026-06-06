package com.mirage.aiagent.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @description: SysConfig实体
 * @author: JOtiancheng
 * @date: 2026-06-05 21:55
 */
@Data
@TableName("sys_config")
public class SysConfigEntity {
    @TableId
    private String key;
    private String value;
}
