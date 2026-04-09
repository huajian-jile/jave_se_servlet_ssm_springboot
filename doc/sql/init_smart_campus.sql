-- 智慧校园综合管理系统 - 演示库表（MySQL 8+）
-- 含：基础数据 + 成绩与考务；不使用数据库外键，关联与级联删除由应用层处理

CREATE DATABASE IF NOT EXISTS smart_campus
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE smart_campus;

DROP TABLE IF EXISTS exam_score;
DROP TABLE IF EXISTS exam_subject;
DROP TABLE IF EXISTS exam;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS class_info;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role;

CREATE TABLE sys_role (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    role_code   VARCHAR(32)  NOT NULL COMMENT 'SUPER_ADMIN, ACADEMIC, FINANCE, TEACHER, STUDENT, PARENT',
    role_name   VARCHAR(64)  NOT NULL,
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色';

CREATE TABLE class_info (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    class_name    VARCHAR(64)  NOT NULL COMMENT '如：高一(1)班',
    grade         VARCHAR(32)  NOT NULL COMMENT '年级',
    head_teacher  VARCHAR(64)  DEFAULT NULL COMMENT '班主任姓名',
    room_location VARCHAR(128) DEFAULT NULL COMMENT '教室位置',
    capacity      INT UNSIGNED NOT NULL DEFAULT 50 COMMENT '容纳人数',
    status        VARCHAR(16)  NOT NULL DEFAULT '在读' COMMENT '在读/毕业/撤销',
    UNIQUE KEY uk_class_name (class_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级';

CREATE TABLE student (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    student_no      VARCHAR(32)  NOT NULL COMMENT '学号',
    name            VARCHAR(64)  NOT NULL,
    gender          VARCHAR(8)   NOT NULL COMMENT '男/女',
    id_card         VARCHAR(32)  DEFAULT NULL COMMENT '身份证号（演示未加密）',
    enroll_year     INT UNSIGNED NOT NULL COMMENT '入学年份',
    origin_place    VARCHAR(128) DEFAULT NULL COMMENT '生源地',
    home_address    VARCHAR(256) DEFAULT NULL COMMENT '家庭住址',
    guardian_name   VARCHAR(64)  DEFAULT NULL,
    guardian_phone  VARCHAR(32)  DEFAULT NULL,
    class_id        BIGINT UNSIGNED DEFAULT NULL,
    status          VARCHAR(16)  NOT NULL DEFAULT '在读' COMMENT '在读/休学/复学/退学',
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_student_class (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生基础信息';

-- 考试：名称、时间范围、参考年级、发布状态（成绩发布前仅教务/教师可录入；发布后学生/家长可见）
CREATE TABLE exam (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    exam_name     VARCHAR(128) NOT NULL COMMENT '如：2023-2024第一学期期中联考',
    start_date    DATE         NOT NULL,
    end_date      DATE         NOT NULL,
    target_grade  VARCHAR(32)  NOT NULL COMMENT '参考年级，如：高一',
    status        VARCHAR(16)  NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT录入中 PUBLISHED已发布',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考试';

CREATE TABLE exam_subject (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    exam_id       BIGINT UNSIGNED NOT NULL,
    subject_name  VARCHAR(64)  NOT NULL COMMENT '语文、数学、英语等',
    weight        DECIMAL(8, 4) NOT NULL DEFAULT 1.0000 COMMENT '权重（各科加权，建议合计为1）',
    full_score    DECIMAL(8, 2) NOT NULL DEFAULT 100.00 COMMENT '本科满分',
    UNIQUE KEY uk_exam_subject (exam_id, subject_name),
    KEY idx_exam_subject_exam (exam_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考试科目与权重';

CREATE TABLE exam_score (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    exam_subject_id   BIGINT UNSIGNED NOT NULL,
    student_id        BIGINT UNSIGNED NOT NULL,
    score_value       DECIMAL(8, 2)   NOT NULL COMMENT '得分',
    UNIQUE KEY uk_subject_student (exam_subject_id, student_id),
    KEY idx_score_student (student_id),
    KEY idx_score_subject (exam_subject_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生单科成绩';

CREATE TABLE sys_user (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username         VARCHAR(64)  NOT NULL,
    password_plain   VARCHAR(128) NOT NULL COMMENT '演示明文密码',
    real_name        VARCHAR(64)  NOT NULL,
    role_id          BIGINT UNSIGNED NOT NULL,
    linked_student_id BIGINT UNSIGNED DEFAULT NULL COMMENT '学生/家长账号关联的学生主键，用于仅查看本人成绩',
    created_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username),
    KEY idx_user_linked_student (linked_student_id),
    KEY idx_user_role (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录用户';

INSERT INTO sys_role (role_code, role_name) VALUES
    ('SUPER_ADMIN', '超级管理员'),
    ('ACADEMIC', '教务管理员'),
    ('FINANCE', '财务人员'),
    ('TEACHER', '教师'),
    ('STUDENT', '学生'),
    ('PARENT', '家长');

INSERT INTO class_info (class_name, grade, head_teacher, room_location, capacity, status) VALUES
    ('高一(1)班', '高一', '李老师', '教学楼A-201', 50, '在读'),
    ('高一(2)班', '高一', '赵老师', '教学楼A-202', 48, '在读'),
    ('高二(1)班', '高二', '钱老师', '教学楼B-301', 50, '在读');

-- 高一 18 人 + 高二 6 人，便于排名/及格率/优秀率分析
INSERT INTO student (student_no, name, gender, id_card, enroll_year, origin_place, home_address,
                     guardian_name, guardian_phone, class_id, status) VALUES
    ('2024010101', '刘一', '男', '110101200801011234', 2024, '北京市', '北京市海淀区', '刘先生', '13800001001', 1, '在读'),
    ('2024010102', '陈二', '女', '110101200802021234', 2024, '上海市', '上海市浦东新区', '陈女士', '13800001002', 1, '在读'),
    ('2024010103', '王小明', '男', NULL, 2024, '深圳市', '深圳市南山区', '王先生', '13800001003', 1, '在读'),
    ('2024010104', '钱七', '男', NULL, 2024, '杭州市', '杭州市西湖区', '钱先生', '13800001004', 1, '在读'),
    ('2024010105', '孙八', '女', NULL, 2024, '南京市', '南京市鼓楼区', '孙女士', '13800001005', 1, '在读'),
    ('2024010106', '李九', '男', NULL, 2024, '成都市', '成都市武侯区', '李先生', '13800001006', 1, '在读'),
    ('2024010107', '吴十', '女', NULL, 2024, '武汉市', '武汉市洪山区', '吴女士', '13800001007', 1, '在读'),
    ('2024010108', '郑一', '男', NULL, 2024, '西安市', '西安市雁塔区', '郑先生', '13800001008', 1, '在读'),
    ('2024010109', '王二', '女', NULL, 2024, '重庆市', '重庆市渝北区', '王女士', '13800001009', 1, '在读'),
    ('2024010110', '冯三', '男', NULL, 2024, '天津市', '天津市南开区', '冯先生', '13800001010', 1, '在读'),
    ('2024010201', '赵甲', '男', NULL, 2024, '苏州市', '苏州市工业园区', '赵先生', '13800002001', 2, '在读'),
    ('2024010202', '钱乙', '女', NULL, 2024, '长沙市', '长沙市岳麓区', '钱女士', '13800002002', 2, '在读'),
    ('2024010203', '孙丙', '男', NULL, 2024, '郑州市', '郑州市金水区', '孙先生', '13800002003', 2, '在读'),
    ('2024010204', '李丁', '女', NULL, 2024, '青岛市', '青岛市市南区', '李女士', '13800002004', 2, '在读'),
    ('2024010205', '周戊', '男', NULL, 2024, '大连市', '大连市沙河口区', '周先生', '13800002005', 2, '在读'),
    ('2024010206', '吴己', '女', NULL, 2024, '厦门市', '厦门市思明区', '吴女士', '13800002006', 2, '在读'),
    ('2024010207', '郑庚', '男', NULL, 2024, '合肥市', '合肥市蜀山区', '郑先生', '13800002007', 2, '在读'),
    ('2024010208', '王辛', '女', NULL, 2024, '福州市', '福州市鼓楼区', '王女士', '13800002008', 2, '在读'),
    ('2023010201', '周三', '男', NULL, 2023, '广州市', '广州市天河区', '周先生', '13800003001', 3, '在读'),
    ('2023010202', '陈楠', '女', NULL, 2023, '佛山市', '佛山市禅城区', '陈女士', '13800003002', 3, '在读'),
    ('2023010203', '林峰', '男', NULL, 2023, '东莞市', '东莞市南城', '林先生', '13800003003', 3, '在读'),
    ('2023010204', '黄悦', '女', NULL, 2023, '中山市', '中山市石岐区', '黄女士', '13800003004', 3, '在读'),
    ('2023010205', '高磊', '男', NULL, 2023, '珠海市', '珠海市香洲区', '高先生', '13800003005', 3, '在读'),
    ('2023010206', '徐婧', '女', NULL, 2023, '惠州市', '惠州市惠城区', '徐女士', '13800003006', 3, '在读');

INSERT INTO sys_user (username, password_plain, real_name, role_id, linked_student_id) VALUES
    ('admin', 'demo123', '系统管理员', 1, NULL),
    ('jiaowu', 'demo123', '张老师', 2, NULL),
    ('teacher01', 'demo123', '李老师', 4, NULL),
    ('student01', 'demo123', '王小明', 5, NULL);

UPDATE sys_user u
INNER JOIN student s ON s.student_no = '2024010103'
SET u.linked_student_id = s.id
WHERE u.username = 'student01';

-- 演示考试：高一期中（已发布，含三科权重）；高二模拟（录入中）
INSERT INTO exam (exam_name, start_date, end_date, target_grade, status) VALUES
    ('2024-2025学年第一学期期中联考', '2024-11-05', '2024-11-08', '高一', 'PUBLISHED'),
    ('2024-2025学年第一学期阶段测验', '2024-10-15', '2024-10-16', '高二', 'DRAFT');

INSERT INTO exam_subject (exam_id, subject_name, weight, full_score) VALUES
    (1, '语文', 0.35, 150.00),
    (1, '数学', 0.35, 150.00),
    (1, '英语', 0.30, 150.00),
    (2, '语文', 0.50, 100.00),
    (2, '数学', 0.50, 100.00);

-- 另一次高一已发布考试（用于「进退步」「个人总分趋势」演示；分数略低于期中）
INSERT INTO exam (exam_name, start_date, end_date, target_grade, status) VALUES
    ('2024年10月教学质量诊断', '2024-10-08', '2024-10-10', '高一', 'PUBLISHED');

INSERT INTO exam_subject (exam_id, subject_name, weight, full_score) VALUES
    (3, '语文', 0.35, 150.00),
    (3, '数学', 0.35, 150.00),
    (3, '英语', 0.30, 150.00);

-- 期中成绩（高一 18 人 × 3 科）：分数拉开梯度，便于观察排名、及格线(90)、优秀线(127.5)
INSERT INTO exam_score (exam_subject_id, student_id, score_value)
SELECT es.id, st.id, sc.v
FROM (
    SELECT '2024010101' AS sn, '语文' AS subj, 118.0 AS v UNION ALL SELECT '2024010101', '数学', 132.0 UNION ALL SELECT '2024010101', '英语', 125.0 UNION ALL
    SELECT '2024010102', '语文', 105.0 UNION ALL SELECT '2024010102', '数学', 128.0 UNION ALL SELECT '2024010102', '英语', 118.0 UNION ALL
    SELECT '2024010103', '语文', 98.0 UNION ALL SELECT '2024010103', '数学', 115.0 UNION ALL SELECT '2024010103', '英语', 110.0 UNION ALL
    SELECT '2024010104', '语文', 112.0 UNION ALL SELECT '2024010104', '数学', 125.0 UNION ALL SELECT '2024010104', '英语', 119.0 UNION ALL
    SELECT '2024010105', '语文', 88.0 UNION ALL SELECT '2024010105', '数学', 95.0 UNION ALL SELECT '2024010105', '英语', 90.0 UNION ALL
    SELECT '2024010106', '语文', 125.0 UNION ALL SELECT '2024010106', '数学', 138.0 UNION ALL SELECT '2024010106', '英语', 130.0 UNION ALL
    SELECT '2024010107', '语文', 76.0 UNION ALL SELECT '2024010107', '数学', 82.0 UNION ALL SELECT '2024010107', '英语', 79.0 UNION ALL
    SELECT '2024010108', '语文', 108.0 UNION ALL SELECT '2024010108', '数学', 118.0 UNION ALL SELECT '2024010108', '英语', 112.0 UNION ALL
    SELECT '2024010109', '语文', 95.0 UNION ALL SELECT '2024010109', '数学', 102.0 UNION ALL SELECT '2024010109', '英语', 98.0 UNION ALL
    SELECT '2024010110', '语文', 102.0 UNION ALL SELECT '2024010110', '数学', 115.0 UNION ALL SELECT '2024010110', '英语', 108.0 UNION ALL
    SELECT '2024010201', '语文', 110.0 UNION ALL SELECT '2024010201', '数学', 120.0 UNION ALL SELECT '2024010201', '英语', 115.0 UNION ALL
    SELECT '2024010202', '语文', 92.0 UNION ALL SELECT '2024010202', '数学', 98.0 UNION ALL SELECT '2024010202', '英语', 95.0 UNION ALL
    SELECT '2024010203', '语文', 128.0 UNION ALL SELECT '2024010203', '数学', 135.0 UNION ALL SELECT '2024010203', '英语', 132.0 UNION ALL
    SELECT '2024010204', '语文', 85.0 UNION ALL SELECT '2024010204', '数学', 90.0 UNION ALL SELECT '2024010204', '英语', 88.0 UNION ALL
    SELECT '2024010205', '语文', 104.0 UNION ALL SELECT '2024010205', '数学', 112.0 UNION ALL SELECT '2024010205', '英语', 108.0 UNION ALL
    SELECT '2024010206', '语文', 78.0 UNION ALL SELECT '2024010206', '数学', 85.0 UNION ALL SELECT '2024010206', '英语', 80.0 UNION ALL
    SELECT '2024010207', '语文', 118.0 UNION ALL SELECT '2024010207', '数学', 122.0 UNION ALL SELECT '2024010207', '英语', 120.0 UNION ALL
    SELECT '2024010208', '语文', 100.0 UNION ALL SELECT '2024010208', '数学', 108.0 UNION ALL SELECT '2024010208', '英语', 105.0
) sc
JOIN student st ON st.student_no = sc.sn
JOIN exam_subject es ON es.exam_id = 1 AND es.subject_name = sc.subj;

-- 高二阶段测验（6 人 × 2 科，录入中，教师端可继续补录）
INSERT INTO exam_score (exam_subject_id, student_id, score_value)
SELECT es.id, st.id, sc.v
FROM (
    SELECT '2023010201' AS sn, '语文' AS subj, 82.0 AS v UNION ALL SELECT '2023010201', '数学', 78.0 UNION ALL
    SELECT '2023010202', '语文', 75.0 UNION ALL SELECT '2023010202', '数学', 80.0 UNION ALL
    SELECT '2023010203', '语文', 90.0 UNION ALL SELECT '2023010203', '数学', 88.0 UNION ALL
    SELECT '2023010204', '语文', 68.0 UNION ALL SELECT '2023010204', '数学', 72.0 UNION ALL
    SELECT '2023010205', '语文', 95.0 UNION ALL SELECT '2023010205', '数学', 92.0 UNION ALL
    SELECT '2023010206', '语文', 80.0 UNION ALL SELECT '2023010206', '数学', 85.0
) sc
JOIN student st ON st.student_no = sc.sn
JOIN exam_subject es ON es.exam_id = 2 AND es.subject_name = sc.subj;
