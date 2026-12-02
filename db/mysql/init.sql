-- =====================================================================
-- 知序 · AI 学习工作室 —— MySQL 8 初始化脚本（用 root 执行一次）
--
--    mysql -u root -p < db/mysql/init.sql
--
-- 说明：
--   1. 数据库固定使用 utf8mb4 / utf8mb4_0900_ai_ci（MySQL 8 默认排序规则）。
--   2. 应用账号默认 learning / learning123，可用环境变量覆盖：
--        DB_USERNAME / DB_PASSWORD
--   3. 生产环境请替换为强密码，并收紧 GRANT 范围。
-- =====================================================================

CREATE DATABASE IF NOT EXISTS learning_assistant
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'learning'@'localhost' IDENTIFIED BY 'learning123';
CREATE USER IF NOT EXISTS 'learning'@'127.0.0.1' IDENTIFIED BY 'learning123';

GRANT ALL PRIVILEGES ON learning_assistant.* TO 'learning'@'localhost';
GRANT ALL PRIVILEGES ON learning_assistant.* TO 'learning'@'127.0.0.1';

FLUSH PRIVILEGES;

-- 建表脚本由应用启动时自动执行（db.init=true），也可以手工执行：
--   mysql -u learning -p learning_assistant < db/mysql/schema.sql
