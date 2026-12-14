-- 图片地址迁移：绝对 URL -> 相对路径
--
-- 背景：图片文件保存在服务器本地目录（file.upload-dir），数据库只记录访问地址。
-- 以前上传接口会把协议、域名、端口一起写进数据库（如 http://localhost:8080/api/v1/uploads/x.png），
-- 部署后 localhost 会指向用户自己的电脑，图片无法显示。
-- 现在上传接口改为返回相对路径 /api/v1/uploads/x.png，浏览器自动按当前域名补全。
--
-- 涉及字段（共 5 个）：
--   user.avatar
--   concert.poster_image_url
--   artist.profile_image_url
--   artist.header_image_url
--   venue.layout_image_url
--
-- 执行前请先备份数据库：
--   mysqldump -uroot -p --databases graduation --single-transaction > graduation-backup.sql
--
-- 执行后所有值应形如 /api/v1/uploads/xxx.png。

-- user.avatar
UPDATE user SET avatar = REPLACE(avatar, 'http://localhost:8080', '')
WHERE avatar LIKE 'http://localhost:8080/%';
UPDATE user SET avatar = REPLACE(avatar, 'http://127.0.0.1:8080', '')
WHERE avatar LIKE 'http://127.0.0.1:8080/%';

-- concert.poster_image_url
UPDATE concert SET poster_image_url = REPLACE(poster_image_url, 'http://localhost:8080', '')
WHERE poster_image_url LIKE 'http://localhost:8080/%';
UPDATE concert SET poster_image_url = REPLACE(poster_image_url, 'http://127.0.0.1:8080', '')
WHERE poster_image_url LIKE 'http://127.0.0.1:8080/%';

-- artist.profile_image_url
UPDATE artist SET profile_image_url = REPLACE(profile_image_url, 'http://localhost:8080', '')
WHERE profile_image_url LIKE 'http://localhost:8080/%';
UPDATE artist SET profile_image_url = REPLACE(profile_image_url, 'http://127.0.0.1:8080', '')
WHERE profile_image_url LIKE 'http://127.0.0.1:8080/%';

-- artist.header_image_url
UPDATE artist SET header_image_url = REPLACE(header_image_url, 'http://localhost:8080', '')
WHERE header_image_url LIKE 'http://localhost:8080/%';
UPDATE artist SET header_image_url = REPLACE(header_image_url, 'http://127.0.0.1:8080', '')
WHERE header_image_url LIKE 'http://127.0.0.1:8080/%';

-- venue.layout_image_url
UPDATE venue SET layout_image_url = REPLACE(layout_image_url, 'http://localhost:8080', '')
WHERE layout_image_url LIKE 'http://localhost:8080/%';
UPDATE venue SET layout_image_url = REPLACE(layout_image_url, 'http://127.0.0.1:8080', '')
WHERE layout_image_url LIKE 'http://127.0.0.1:8080/%';

-- 如果数据库里还有其他历史地址（例如旧的内网穿透域名），按同样方式把前缀替换掉即可，
-- 例如：
-- UPDATE user SET avatar = REPLACE(avatar, 'https://旧域名', '')
-- WHERE avatar LIKE 'https://旧域名/%';

-- 验证：以下查询应返回 0 行
SELECT 'user.avatar' AS field, avatar AS value FROM user
WHERE avatar LIKE 'http://localhost:8080/%' OR avatar LIKE 'http://127.0.0.1:8080/%'
UNION ALL
SELECT 'concert.poster_image_url', poster_image_url FROM concert
WHERE poster_image_url LIKE 'http://localhost:8080/%' OR poster_image_url LIKE 'http://127.0.0.1:8080/%'
UNION ALL
SELECT 'artist.profile_image_url', profile_image_url FROM artist
WHERE profile_image_url LIKE 'http://localhost:8080/%' OR profile_image_url LIKE 'http://127.0.0.1:8080/%'
UNION ALL
SELECT 'artist.header_image_url', header_image_url FROM artist
WHERE header_image_url LIKE 'http://localhost:8080/%' OR header_image_url LIKE 'http://127.0.0.1:8080/%'
UNION ALL
SELECT 'venue.layout_image_url', layout_image_url FROM venue
WHERE layout_image_url LIKE 'http://localhost:8080/%' OR layout_image_url LIKE 'http://127.0.0.1:8080/%';
