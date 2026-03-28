-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS appstore DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE appstore;

-- APP表
CREATE TABLE IF NOT EXISTS `app` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(100) NOT NULL COMMENT '应用名称',
    `icon` VARCHAR(255) DEFAULT NULL COMMENT '应用图标路径',
    `description` TEXT COMMENT '应用简介',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '应用分类',
    `developer` VARCHAR(100) DEFAULT NULL COMMENT '开发者',
    `system_requirements` TEXT COMMENT '系统要求',
    `screenshots` TEXT COMMENT '截图列表(JSON数组)',
    `downloads` INT DEFAULT 0 COMMENT '下载次数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_category` (`category`),
    INDEX `idx_downloads` (`downloads`),
    INDEX `idx_update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='应用表';

-- 版本表
CREATE TABLE IF NOT EXISTS `version` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `app_id` BIGINT NOT NULL COMMENT '应用ID',
    `version_number` VARCHAR(50) NOT NULL COMMENT '版本号',
    `release_date` DATE NOT NULL COMMENT '发布日期',
    `file_size` VARCHAR(20) DEFAULT NULL COMMENT '文件大小',
    `md5` VARCHAR(32) DEFAULT NULL COMMENT 'MD5校验值',
    `changelog` TEXT COMMENT '更新日志',
    `file_path` VARCHAR(255) DEFAULT NULL COMMENT '文件路径',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_app_id` (`app_id`),
    INDEX `idx_release_date` (`release_date`),
    CONSTRAINT `fk_version_app` FOREIGN KEY (`app_id`) REFERENCES `app` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='版本表';

-- 快速链接表
CREATE TABLE IF NOT EXISTS `quick_link` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `app_id` BIGINT NOT NULL COMMENT '应用ID',
    `link_type` VARCHAR(50) NOT NULL COMMENT '链接类型(website/docs/community/feedback)',
    `title` VARCHAR(100) NOT NULL COMMENT '链接标题',
    `url` VARCHAR(500) NOT NULL COMMENT '链接地址',
    `icon` VARCHAR(50) DEFAULT NULL COMMENT '图标名称',
    `sort_order` INT DEFAULT 0 COMMENT '排序顺序',
    PRIMARY KEY (`id`),
    INDEX `idx_app_id` (`app_id`),
    CONSTRAINT `fk_quick_link_app` FOREIGN KEY (`app_id`) REFERENCES `app` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='快速链接表';

-- 下载记录表
CREATE TABLE IF NOT EXISTS `download_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version_id` BIGINT NOT NULL COMMENT '版本ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-失败 1-成功',
    `download_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '下载时间',
    PRIMARY KEY (`id`),
    INDEX `idx_version_id` (`version_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_download_time` (`download_time`),
    CONSTRAINT `fk_download_version` FOREIGN KEY (`version_id`) REFERENCES `version` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='下载记录表';

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    INDEX `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 插入默认测试用户 (密码: 123456，加盐后MD5)
INSERT INTO `user` (`username`, `password`, `email`, `nickname`, `status`) VALUES
('admin', '06016c962b297159380d4ad5546eb84d', 'admin@appstore.com', '管理员', 1),
('test', '06016c962b297159380d4ad5546eb84d', 'test@appstore.com', '测试用户', 1);


-- =====================================================
-- 预制数据
-- =====================================================

-- 插入APP数据
INSERT INTO `app` (`id`, `name`, `icon`, `description`, `category`, `developer`, `system_requirements`, `screenshots`, `downloads`) VALUES
(1, '微信', '/images/apps/wechat.svg', '微信是一款跨平台的通讯工具，支持单人、多人参与。通过手机网络发送语音、图片、视频和文字。', '社交通讯', '腾讯科技', 'Android 5.0+ / iOS 11.0+', '["/images/screenshots/wechat/screenshot-1.svg","/images/screenshots/wechat/screenshot-2.svg"]', 50000000),
(2, '支付宝', '/images/apps/alipay.svg', '支付宝是国内领先的第三方支付平台，致力于为用户提供安全快速的电子支付/网上支付/安全支付/手机支付体验。', '金融理财', '蚂蚁集团', 'Android 5.0+ / iOS 11.0+', '["/images/screenshots/alipay/screenshot-1.svg","/images/screenshots/alipay/screenshot-2.svg"]', 45000000),
(3, 'VS Code', '/images/apps/vscode.svg', 'Visual Studio Code是一款由微软开发且跨平台的免费源代码编辑器。该软件支持语法高亮、代码自动补全、代码重构功能。', '开发工具', 'Microsoft', 'Windows 10+ / macOS 10.15+ / Linux', '["/images/screenshots/vscode/screenshot-1.svg","/images/screenshots/vscode/screenshot-2.svg"]', 30000000),
(4, '网易云音乐', '/images/apps/netease-music.svg', '网易云音乐是一款专注于发现与分享的音乐产品，依托专业音乐人、DJ、好友推荐及社交功能，为用户打造全新的音乐生活。', '影音娱乐', '网易公司', 'Android 5.0+ / iOS 11.0+', '["/images/screenshots/netease-music/screenshot-1.svg","/images/screenshots/netease-music/screenshot-2.svg"]', 25000000),
(5, 'Notion', '/images/apps/notion.svg', 'Notion是一款将笔记、知识库和任务管理整合的协作工具，支持Markdown语法，可以创建文档、数据库、看板等。', '效率办公', 'Notion Labs', 'Windows 10+ / macOS 10.13+ / iOS 13.0+ / Android 7.0+', '["/images/screenshots/notion/screenshot-1.svg","/images/screenshots/notion/screenshot-2.svg"]', 15000000),
(6, '钉钉', '/images/apps/dingtalk.svg', '钉钉是阿里巴巴集团专为中国企业打造的免费沟通和协同的多端平台，提供PC版、Web版、Mac版和手机版。', '效率办公', '阿里巴巴', 'Android 5.0+ / iOS 11.0+', '["/images/screenshots/dingtalk/screenshot-1.svg","/images/screenshots/dingtalk/screenshot-2.svg"]', 35000000),
(7, '抖音', '/images/apps/douyin.svg', '抖音短视频是一款音乐创意短视频社交软件，是一个专注年轻人的音乐短视频社区平台。', '影音娱乐', '字节跳动', 'Android 5.0+ / iOS 11.0+', '["/images/screenshots/douyin/screenshot-1.svg","/images/screenshots/douyin/screenshot-2.svg"]', 60000000),
(8, 'Figma', '/images/apps/figma.svg', 'Figma是一款基于浏览器的协作式UI设计工具，支持多人实时协作，是目前最流行的界面设计工具之一。', '开发工具', 'Figma Inc.', 'Chrome 80+ / Safari 13+ / Firefox 75+ / Edge 80+', '["/images/screenshots/figma/screenshot-1.svg","/images/screenshots/figma/screenshot-2.svg"]', 12000000);

-- 插入版本数据
INSERT INTO `version` (`app_id`, `version_number`, `release_date`, `file_size`, `md5`, `changelog`, `file_path`) VALUES
-- 微信版本
(1, '8.0.45', '2024-01-15', '256MB', 'a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6', '1. 优化了小程序性能\n2. 修复了部分已知问题\n3. 提升了整体稳定性', '/downloads/wechat-8.0.45.apk'),
(1, '8.0.44', '2024-01-01', '254MB', 'b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7', '1. 新增视频号直播功能\n2. 优化了聊天体验\n3. 修复了若干bug', '/downloads/wechat-8.0.44.apk'),
(1, '8.0.43', '2023-12-15', '252MB', 'c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8', '1. 支持更多表情包\n2. 优化了朋友圈加载速度\n3. 提升了消息发送成功率', '/downloads/wechat-8.0.43.apk'),
-- 支付宝版本
(2, '10.5.36', '2024-01-10', '128MB', 'd4e5f6g7h8i9j0k1l2m3n4o5p6q7r8s9', '1. 优化了支付流程\n2. 新增数字人民币功能\n3. 修复了部分已知问题', '/downloads/alipay-10.5.36.apk'),
(2, '10.5.35', '2023-12-20', '126MB', 'e5f6g7h8i9j0k1l2m3n4o5p6q7r8s9t0', '1. 提升了扫码速度\n2. 优化了理财产品展示\n3. 修复了若干bug', '/downloads/alipay-10.5.35.apk'),
-- VS Code版本
(3, '1.85.2', '2024-01-12', '95MB', 'f6g7h8i9j0k1l2m3n4o5p6q7r8s9t0u1', '1. 新增AI代码补全功能\n2. 优化了Git集成\n3. 修复了扩展兼容性问题', '/downloads/vscode-1.85.2.exe'),
(3, '1.85.1', '2024-01-05', '94MB', 'g7h8i9j0k1l2m3n4o5p6q7r8s9t0u1v2', '1. 改进了搜索功能\n2. 优化了内存占用\n3. 修复了终端显示问题', '/downloads/vscode-1.85.1.exe'),
-- 网易云音乐版本
(4, '9.0.65', '2024-01-08', '85MB', 'h8i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3', '1. 新增一起听功能\n2. 优化了音质选择\n3. 修复了播放列表同步问题', '/downloads/netease-9.0.65.apk'),
(4, '9.0.64', '2023-12-25', '84MB', 'i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4', '1. 支持更多音频格式\n2. 优化了歌词显示\n3. 提升了推荐算法准确度', '/downloads/netease-9.0.64.apk'),
-- Notion版本
(5, '3.2.0', '2024-01-11', '120MB', 'j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5', '1. 新增AI写作助手\n2. 优化了数据库视图\n3. 修复了同步延迟问题', '/downloads/notion-3.2.0.dmg'),
(5, '3.1.0', '2023-12-18', '118MB', 'k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6', '1. 支持更多模板\n2. 优化了移动端体验\n3. 修复了导出功能bug', '/downloads/notion-3.1.0.dmg'),
-- 钉钉版本
(6, '7.5.10', '2024-01-14', '180MB', 'l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6a7', '1. 新增智能会议纪要\n2. 优化了视频会议质量\n3. 修复了消息通知问题', '/downloads/dingtalk-7.5.10.apk'),
(6, '7.5.9', '2024-01-02', '178MB', 'm3n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8', '1. 支持更多审批模板\n2. 优化了日程管理\n3. 提升了文件传输速度', '/downloads/dingtalk-7.5.9.apk'),
-- 抖音版本
(7, '28.5.0', '2024-01-13', '200MB', 'n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9', '1. 新增AI特效滤镜\n2. 优化了视频推荐算法\n3. 修复了直播卡顿问题', '/downloads/douyin-28.5.0.apk'),
(7, '28.4.0', '2024-01-03', '198MB', 'o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9d0', '1. 支持更长视频发布\n2. 优化了评论互动体验\n3. 修复了若干已知问题', '/downloads/douyin-28.4.0.apk'),
-- Figma版本
(8, '116.15.6', '2024-01-09', '75MB', 'p6q7r8s9t0u1v2w3x4y5z6a7b8c9d0e1', '1. 新增Dev Mode功能\n2. 优化了组件库管理\n3. 修复了协作冲突问题', '/downloads/figma-116.15.6.dmg'),
(8, '116.15.5', '2023-12-28', '74MB', 'q7r8s9t0u1v2w3x4y5z6a7b8c9d0e1f2', '1. 支持更多插件\n2. 优化了原型交互\n3. 提升了导出图片质量', '/downloads/figma-116.15.5.dmg');

-- 插入快速链接数据
INSERT INTO `quick_link` (`app_id`, `link_type`, `title`, `url`, `icon`, `sort_order`) VALUES
-- 微信链接
(1, 'website', '官方网站', 'https://weixin.qq.com', 'website', 1),
(1, 'docs', '帮助文档', 'https://kf.qq.com/product/weixin.html', 'docs', 2),
(1, 'community', '开发者社区', 'https://developers.weixin.qq.com', 'community', 3),
-- 支付宝链接
(2, 'website', '官方网站', 'https://www.alipay.com', 'website', 1),
(2, 'docs', '帮助中心', 'https://cshall.alipay.com', 'docs', 2),
(2, 'community', '开放平台', 'https://open.alipay.com', 'community', 3),
-- VS Code链接
(3, 'website', '官方网站', 'https://code.visualstudio.com', 'website', 1),
(3, 'docs', '官方文档', 'https://code.visualstudio.com/docs', 'docs', 2),
(3, 'community', 'GitHub', 'https://github.com/microsoft/vscode', 'community', 3),
(3, 'feedback', '问题反馈', 'https://github.com/microsoft/vscode/issues', 'feedback', 4),
-- 网易云音乐链接
(4, 'website', '官方网站', 'https://music.163.com', 'website', 1),
(4, 'docs', '帮助中心', 'https://music.163.com/st/web-faq', 'docs', 2),
(4, 'community', '云音乐社区', 'https://music.163.com/discover', 'community', 3),
-- Notion链接
(5, 'website', '官方网站', 'https://www.notion.so', 'website', 1),
(5, 'docs', '帮助文档', 'https://www.notion.so/help', 'docs', 2),
(5, 'community', '模板库', 'https://www.notion.so/templates', 'community', 3),
-- 钉钉链接
(6, 'website', '官方网站', 'https://www.dingtalk.com', 'website', 1),
(6, 'docs', '帮助中心', 'https://www.dingtalk.com/help', 'docs', 2),
(6, 'community', '开放平台', 'https://open.dingtalk.com', 'community', 3),
-- 抖音链接
(7, 'website', '官方网站', 'https://www.douyin.com', 'website', 1),
(7, 'docs', '帮助中心', 'https://www.douyin.com/help', 'docs', 2),
(7, 'community', '创作者中心', 'https://creator.douyin.com', 'community', 3),
-- Figma链接
(8, 'website', '官方网站', 'https://www.figma.com', 'website', 1),
(8, 'docs', '帮助文档', 'https://help.figma.com', 'docs', 2),
(8, 'community', '社区资源', 'https://www.figma.com/community', 'community', 3),
(8, 'feedback', '问题反馈', 'https://www.figma.com/contact', 'feedback', 4);
