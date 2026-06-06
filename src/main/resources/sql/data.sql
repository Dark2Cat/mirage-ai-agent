-- PostgreSQL 数据库初始化脚本
-- 插入默认标记：未初始化
INSERT INTO sys_config (key, value)
VALUES ('kb_initialized', 'false')
ON CONFLICT (key) DO NOTHING;