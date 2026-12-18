-- =====================================================
-- HiroFan Video Platform - MySQL 数据库初始化脚本
-- 执行方式：mysql -u root -p < init.sql
-- =====================================================

-- --- auth-service 数据库 ---
CREATE DATABASE IF NOT EXISTS hirofan_auth
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE hirofan_auth;

DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    username        VARCHAR(50)      NOT NULL                COMMENT '用户名',
    password        VARCHAR(100)     NOT NULL                COMMENT 'BCrypt 加密密码',
    nickname        VARCHAR(50)      NOT NULL                COMMENT '昵称',
    email           VARCHAR(100)     DEFAULT NULL            COMMENT '邮箱',
    phone           VARCHAR(20)      DEFAULT NULL            COMMENT '手机号',
    avatar          VARCHAR(500)     DEFAULT NULL            COMMENT '头像 URL',
    role            TINYINT          NOT NULL DEFAULT 1      COMMENT '角色 1=普通用户 9=管理员',
    status          TINYINT          NOT NULL DEFAULT 1      COMMENT '状态 1=正常 0=禁用',
    create_time     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户账号表';


-- --- user-service 数据库 ---
CREATE DATABASE IF NOT EXISTS hirofan_user
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE hirofan_user;

DROP TABLE IF EXISTS t_user_profile;
CREATE TABLE t_user_profile (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id         BIGINT UNSIGNED NOT NULL                COMMENT '关联 t_user.id',
    nickname        VARCHAR(50)      DEFAULT NULL,
    avatar          VARCHAR(500)     DEFAULT NULL,
    email           VARCHAR(100)     DEFAULT NULL,
    phone           VARCHAR(20)      DEFAULT NULL,
    bio             VARCHAR(200)     DEFAULT NULL            COMMENT '个人简介',
    gender          VARCHAR(10)      DEFAULT NULL,
    birthday        VARCHAR(20)      DEFAULT NULL,
    level           INT              NOT NULL DEFAULT 1      COMMENT '用户等级',
    points          INT              NOT NULL DEFAULT 0      COMMENT '积分',
    create_time     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户资料表';


-- --- video-service 数据库 ---
CREATE DATABASE IF NOT EXISTS hirofan_video
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE hirofan_video;

DROP TABLE IF EXISTS t_video;
CREATE TABLE t_video (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id         BIGINT UNSIGNED NOT NULL                COMMENT '上传者',
    title           VARCHAR(100)     NOT NULL                COMMENT '视频标题',
    description     VARCHAR(500)     DEFAULT NULL            COMMENT '视频描述',
    cover_url       VARCHAR(500)     DEFAULT NULL            COMMENT '封面图',
    raw_object_key  VARCHAR(500)     NOT NULL                COMMENT 'MinIO 原始视频对象路径',
    hls_object_key  VARCHAR(500)     DEFAULT NULL            COMMENT 'MinIO HLS 切片根路径',
    duration        VARCHAR(20)      DEFAULT NULL            COMMENT '时长 mm:ss',
    file_size       BIGINT           DEFAULT NULL            COMMENT '文件大小 bytes',
    resolution      VARCHAR(20)      DEFAULT NULL            COMMENT '分辨率',
    category        VARCHAR(50)      DEFAULT NULL            COMMENT '分类',
    tags            VARCHAR(500)     DEFAULT NULL            COMMENT '标签 JSON 数组',
    status          TINYINT          NOT NULL DEFAULT 0      COMMENT '0=处理中 1=已发布 2=失败',
    views           INT              NOT NULL DEFAULT 0      COMMENT '播放数',
    likes           INT              NOT NULL DEFAULT 0      COMMENT '点赞数',
    comments        INT              NOT NULL DEFAULT 0      COMMENT '评论数',
    score           DECIMAL(3,2)     DEFAULT NULL            COMMENT '评分',
    create_time     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频表';