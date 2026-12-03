USE reggie;
-- 练习 4 用：给员工表加一个「令牌版本号」
-- 每次修改密码就把版本号 +1，登录时写进 Session，请求时比对，不一致就强制重新登录
ALTER TABLE employee ADD COLUMN token_version INT NOT NULL DEFAULT 0 COMMENT '令牌版本号，改密码时+1使旧会话失效';
SELECT id, username, token_version FROM employee;
