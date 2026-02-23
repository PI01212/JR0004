INSERT INTO student (student_number, student_name, account, password_hash, email, phone, address, avatar, gender, enrollment_date, college, major, class_name, status, education_level)
VALUES
    ('20230001', '张伟', 'zhangwei', 'e10adc3949ba59abbe56e057f20f883e', 'zhangwei@example.com', '13800138001', '北京市海淀区中关村大街1号', NULL, 1, '2023-09-01', '计算机科学与技术学院', '软件工程', '软工2301', 1, '本科'),
    ('20230002', '李娜', 'lina', 'e10adc3949ba59abbe56e057f20f883e', 'lina@example.com', '13800138002', '上海市浦东新区张江路100号', NULL, 2, '2023-09-01', '信息工程学院', '人工智能', 'AI2301', 1, '本科'),
    ('20230003', '王强', 'wangqiang', 'e10adc3949ba59abbe56e057f20f883e', 'wangqiang@example.com', '13800138003', '深圳市南山区科技园南路9号', NULL, 1, '2023-09-01', '数据科学学院', '大数据技术', '大数据2301', 1, '本科'),
    ('20230004', '赵敏', 'zhaomin', 'e10adc3949ba59abbe56e057f20f883e', 'zhaomin@example.com', '13800138004', '杭州市西湖区文三路159号', NULL, 2, '2023-09-01', '计算机科学与技术学院', '网络工程', '网工2301', 1, '本科'),
    ('20230005', '刘洋', 'liuyang', 'e10adc3949ba59abbe56e057f20f883e', 'liuyang@example.com', '13800138005', '广州市天河区黄埔大道西601号', NULL, 1, '2023-09-01', '软件学院', '信息安全', '信安2301', 1, '本科');


-- 张伟
INSERT INTO student_skills (student_id, skill_name, proficiency_level, certificate, acquired_date, description)
VALUES
    (1, 'Java', '高级', 'Oracle Certified Professional', '2023-01-15', '熟练掌握 Spring Boot、MyBatis 等框架'),
    (1, 'MySQL', '中级', NULL, '2022-11-10', '熟悉数据库设计与优化'),
    (1, 'Linux', '中级', NULL, '2023-03-20', '能编写 Shell 脚本');

-- 李娜
INSERT INTO student_skills (student_id, skill_name, proficiency_level, certificate, acquired_date, description)
VALUES
    (2, 'Python', '高级', 'Python Institute PCAP', '2023-02-10', '擅长数据分析与机器学习'),
    (2, 'TensorFlow', '中级', NULL, '2023-04-05', '完成多个图像识别项目'),
    (2, 'SQL', '中级', NULL, '2022-12-01', '熟练使用 Pandas + SQL');

-- 王强
INSERT INTO student_skills (student_id, skill_name, proficiency_level, certificate, acquired_date, description)
VALUES
    (3, 'Hadoop', '中级', NULL, '2023-03-01', '熟悉 HDFS 和 MapReduce'),
    (3, 'Spark', '中级', NULL, '2023-04-12', '使用 Spark 进行实时数据处理'),
    (3, 'Scala', '初级', NULL, '2023-01-20', '配合 Spark 使用');

-- 赵敏
INSERT INTO student_skills (student_id, skill_name, proficiency_level, certificate, acquired_date, description)
VALUES
    (4, 'JavaScript', '高级', NULL, '2022-10-15', '精通 Vue 和 React'),
    (4, 'Vue.js', '高级', NULL, '2022-11-20', '开发过多个中后台系统'),
    (4, 'Node.js', '中级', NULL, '2023-02-28', '能搭建 RESTful API 服务');

-- 刘洋
INSERT INTO student_skills (student_id, skill_name, proficiency_level, certificate, acquired_date, description)
VALUES
    (5, '网络安全', '高级', 'CISP', '2023-01-10', '熟悉渗透测试与漏洞修复'),
    (5, 'Kali Linux', '中级', NULL, '2022-12-05', '常用安全工具如 Metasploit'),
    (5, 'Python', '中级', NULL, '2023-03-15', '用于自动化安全脚本');

INSERT INTO Company (name, address, phone, email, website, description, create_time, update_time)
VALUES
    ('腾讯科技有限公司', '广东省深圳市南山区高新科技园腾讯大厦', '0755-86013388', 'hr@tencent.com', 'https://www.tencent.com', '中国领先的互联网综合服务提供商', NOW(), NOW()),
    ('阿里巴巴集团', '浙江省杭州市余杭区文一西路969号', '0571-85022088', 'talent@alibaba-inc.com', 'https://www.alibaba.com', '全球知名的电子商务和科技公司', NOW(), NOW()),
    ('字节跳动', '北京市海淀区知春路甲48号', '010-83434200', 'career@bytedance.com', 'https://www.bytedance.com', '全球短视频与内容平台领导者', NOW(), NOW()),
    ('华为技术有限公司', '广东省深圳市龙岗区坂田华为总部基地', '0755-28780808', 'recruiting@huawei.com', 'https://www.huawei.com', '全球领先的信息与通信技术解决方案供应商', NOW(), NOW());

-- 腾讯（company_id = 1）
INSERT INTO JobPosting (company_id, title, description, location, salary_range, job_type, is_active, active, create_time, update_time)
VALUES
    (1, 'Java后端开发工程师', '负责腾讯云核心系统开发，要求精通Spring Cloud', '深圳', '20K-35K', '全职', 1, 1, NOW(), NOW()),
    (1, '前端开发工程师', '使用Vue/React开发管理后台，3年以上经验', '深圳', '18K-30K', '全职', 1, 1, NOW(), NOW()),
    (1, 'AI算法实习生', '参与推荐系统优化，硕士在读优先', '深圳', '4K-6K', '实习', 1, 1, NOW(), NOW());

-- 阿里巴巴（company_id = 2）
INSERT INTO JobPosting (company_id, title, description, location, salary_range, job_type, is_active, active, create_time, update_time)
VALUES
    (2, '大数据开发工程师', '基于Flink构建实时数仓，熟悉Hadoop生态', '杭州', '25K-40K', '全职', 1, 1, NOW(), NOW()),
    (2, 'Python后端工程师', '开发电商平台服务，要求高并发经验', '杭州', '22K-38K', '全职', 1, 1, NOW(), NOW());

-- 字节跳动（company_id = 3）
INSERT INTO JobPosting (company_id, title, description, location, salary_range, job_type, is_active, active, create_time, update_time)
VALUES
    (3, '前端开发工程师（抖音）', '负责抖音Web端功能开发，精通React', '北京', '25K-45K', '全职', 1, 1, NOW(), NOW()),
    (3, '安全工程师', '负责业务安全防护与攻防演练', '北京', '20K-35K', '全职', 1, 1, NOW(), NOW());

-- 华为（company_id = 4）
INSERT INTO JobPosting (company_id, title, description, location, salary_range, job_type, is_active, active, create_time, update_time)
VALUES
    (4, '嵌入式软件工程师', '开发5G基站底层驱动，C/C++必备', '深圳', '18K-32K', '全职', 1, 1, NOW(), NOW()),
    (4, '网络安全工程师', '负责企业内网安全体系建设', '深圳', '20K-35K', '全职', 1, 1, NOW(), NOW()),
    (4, 'Java开发实习生', '参与内部系统开发，计算机专业大三以上', '深圳', '3K-5K', '实习', 1, 1, NOW(), NOW());