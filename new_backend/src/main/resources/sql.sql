CREATE TABLE `student` (
                           `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '学生唯一标识',
                           `student_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '学号（唯一）',
                           `student_name` VARCHAR(100) NOT NULL COMMENT '学生姓名',
                           `account` VARCHAR(50) COMMENT '账号昵称（可选）',
                           `password_hash` VARCHAR(64) NOT NULL COMMENT 'MD5加密后的密码',
                           `email` VARCHAR(100) COMMENT '邮箱地址',
                           `phone` VARCHAR(20) COMMENT '手机号码',
                           `address` VARCHAR(200) COMMENT '家庭地址',
                           `avatar` VARCHAR(500) COMMENT '头像URL',
                           `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
                           `enrollment_date` DATE COMMENT '入学日期',
                           `college` VARCHAR(100) COMMENT '学院',
                           `major` VARCHAR(100) COMMENT '专业',
                           `education_level` VARCHAR(255) COMMENT '学历',  -- 修正了这里的语法错误
                           `class_name` VARCHAR(50) COMMENT '班级',
                           `status` TINYINT DEFAULT 1 COMMENT '状态：1-在读，2-休学，3-毕业，4-退学',
                           `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                           PRIMARY KEY (`id`),
                           UNIQUE KEY `uk_student_number` (`student_number`),
                           UNIQUE KEY `uk_account` (`account`),
                           KEY `idx_student_name` (`student_name`),
                           KEY `idx_college_major` (`college`, `major`),
                           KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生表';

CREATE TABLE `user` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
                        `username` VARCHAR(255) NOT NULL UNIQUE COMMENT '用户名（唯一）',
                        `account` VARCHAR(255) COMMENT '用户昵称（可选）',
                        `password_hash` VARCHAR(255) NOT NULL COMMENT 'MD5加密后的密码',
                        `email` VARCHAR(255) COMMENT '邮箱地址（可选）',
                        `address` VARCHAR(500) COMMENT '地址',
                        `avatar` VARCHAR(500) COMMENT '头像URL',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE `student_skills` (
                                  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '技能记录ID',
                                  `student_id` BIGINT NOT NULL COMMENT '学生ID',
                                  `skill_name` VARCHAR(100) NOT NULL COMMENT '技能名称',
                                  `proficiency_level` ENUM('初级', '中级', '高级', '专家') NOT NULL COMMENT '熟练程度',
                                  `certificate` VARCHAR(200) COMMENT '相关证书',
                                  `acquired_date` DATE COMMENT '获得日期',
                                  `description` TEXT COMMENT '技能描述',
                                  `report_id` BIGINT COMMENT '报告ID',
                                  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`),
                                  FOREIGN KEY (`student_id`) REFERENCES `student`(`id`) ON DELETE CASCADE,
                                  UNIQUE KEY `uk_student_skill` (`student_id`, `skill_name`),  -- 确保每个学生的技能不重复
                                  KEY `idx_skill_name` (`skill_name`),
                                  KEY `idx_proficiency_level` (`proficiency_level`),
                                  KEY `idx_acquired_date` (`acquired_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生技能表';

INSERT INTO `student_skills` (`student_id`, `skill_name`, `proficiency_level`, `certificate`, `acquired_date`, `report_id`) VALUES
                                                                                                                   (1, 'Java编程', '中级', 'Oracle Java认证', '2023-06-01','1'),

                                                                                                                   (1, 'MySQL数据库', '中级', NULL, '2023-08-15','1'),
                                                                                                                   (1, 'Spring框架', '初级', NULL, '2024-01-10','1'),
                                                                                                                   (1, 'Python编程', '高级', 'Python高级工程师', '2023-05-20','1'),
                                                                                                                   (1, '机器学习', '高级', '机器学习专家认证', '2023-11-30','1'),
                                                                                                                   (1, '数据可视化', '中级', NULL, '2024-02-15','1'),
                                                                                                                   (1, '网页设计', '中级', 'UI设计认证', '2023-07-01','1'),
                                                                                                                   (1, 'Photoshop', '高级', 'Adobe认证专家', '2023-04-18','1');




-- 确保id列是自增主键
CREATE TABLE IF NOT EXISTS report (
                                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                      student_id BIGINT NOT NULL,
                                      report_url VARCHAR(500),
                                      update_time DATETIME,
                                      INDEX idx_student_id (student_id)
);

CREATE TABLE Company (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,         -- Long 类型对应数据库的 BIGINT
                         name VARCHAR(255) NOT NULL,                   -- 企业名称
                         address VARCHAR(500),                         -- 企业地址
                         phone VARCHAR(20),                            -- 联系电话
                         email VARCHAR(255),                           -- 联系邮箱（可选）
                         website VARCHAR(255),                         -- 公司官网（可选）
                         created_at DATETIME DEFAULT CURRENT_TIMESTAMP -- 创建时间
);

CREATE TABLE JobPosting (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            company_id BIGINT NOT NULL,                   -- 关联企业 ID
                            title VARCHAR(255) NOT NULL,                  -- 职位名称，如“Java开发工程师”
                            description TEXT,                             -- 职位描述
                            location VARCHAR(255),                        -- 工作地点
                            salary_range VARCHAR(100),                    -- 薪资范围，如 “10K-20K”
                            job_type VARCHAR(50),                         -- 职位类型：全职/兼职/实习
                            posted_at DATETIME DEFAULT CURRENT_TIMESTAMP, -- 发布时间
                            is_active BOOLEAN DEFAULT TRUE,               -- 是否仍在招聘

                            FOREIGN KEY (company_id) REFERENCES Company(id) ON DELETE CASCADE
);
alter table company
    add description varchar(255) null;
ALTER TABLE company
    ADD COLUMN create_time DATETIME NULL COMMENT '创建时间',
    ADD COLUMN update_time DATETIME NULL COMMENT '更新时间';

ALTER TABLE jobposting
    ADD COLUMN `active` TINYINT(1) DEFAULT 1 COMMENT '是否有效（1=有效，0=无效）',
    ADD COLUMN `create_time` DATETIME NULL COMMENT '创建时间',
    ADD COLUMN `update_time` DATETIME NULL COMMENT '更新时间';