-- ============================================================
-- 升级脚本：给已存在的 reggie.employee 表补上用户名唯一索引
-- 适用场景：数据库是早期按课件手工建的，没有 idx_username，
--          导致可以注册出重复用户名。
-- 使用方式：mysql -uroot -p reggie < upgrade_add_unique_username.sql
-- 说明：脚本可重复执行；若表中已有重复 username，会报错，需要先清理重复数据。
-- ============================================================

USE `reggie`;

-- 1. 先看有没有重复用户名（有结果就先处理，否则加索引会失败）
SELECT `username`, COUNT(*) AS cnt
FROM `employee`
GROUP BY `username`
HAVING COUNT(*) > 1;

-- 2. 存在则补唯一索引，不存在则跳过
SET @exist := (
  SELECT COUNT(1) FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'employee'
    AND index_name = 'idx_username'
);

SET @ddl := IF(@exist = 0,
  'ALTER TABLE `employee` ADD UNIQUE KEY `idx_username` (`username`)',
  'SELECT ''idx_username 已存在，无需重复添加'' AS result');

PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 确认结果
SHOW INDEX FROM `employee` WHERE Key_name = 'idx_username';
