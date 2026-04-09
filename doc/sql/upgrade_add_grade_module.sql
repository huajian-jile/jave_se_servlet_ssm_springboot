-- 若你已在旧版 init 上建库，可单独执行本脚本增量添加「成绩与考务」表及 student01 关联
-- 不使用数据库外键，关联关系由应用层维护

USE smart_campus;

-- 用户表增加关联学生（若列已存在会报错，可忽略该段）
ALTER TABLE sys_user ADD COLUMN linked_student_id BIGINT UNSIGNED NULL
  COMMENT '学生/家长账号关联的学生主键，用于仅查看本人成绩',
  ADD KEY idx_user_linked_student (linked_student_id);

CREATE TABLE IF NOT EXISTS exam (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    exam_name     VARCHAR(128) NOT NULL,
    start_date    DATE         NOT NULL,
    end_date      DATE         NOT NULL,
    target_grade  VARCHAR(32)  NOT NULL,
    status        VARCHAR(16)  NOT NULL DEFAULT 'DRAFT',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS exam_subject (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    exam_id       BIGINT UNSIGNED NOT NULL,
    subject_name  VARCHAR(64)  NOT NULL,
    weight        DECIMAL(8, 4) NOT NULL DEFAULT 1.0000,
    full_score    DECIMAL(8, 2) NOT NULL DEFAULT 100.00,
    UNIQUE KEY uk_exam_subject (exam_id, subject_name),
    KEY idx_exam_subject_exam (exam_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS exam_score (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    exam_subject_id   BIGINT UNSIGNED NOT NULL,
    student_id        BIGINT UNSIGNED NOT NULL,
    score_value       DECIMAL(8, 2)   NOT NULL,
    UNIQUE KEY uk_subject_student (exam_subject_id, student_id),
    KEY idx_score_student (student_id),
    KEY idx_score_subject (exam_subject_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

UPDATE sys_user u
SET linked_student_id = (SELECT id FROM student s WHERE s.student_no = '2024010103' LIMIT 1)
WHERE u.username = 'student01' AND u.linked_student_id IS NULL;
