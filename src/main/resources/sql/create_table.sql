-- PostgreSQL
-- 系统配置表，用于标记知识库是否初始化
CREATE TABLE IF NOT EXISTS sys_config (
    key VARCHAR(64) PRIMARY KEY,
    value VARCHAR(1024)
);

