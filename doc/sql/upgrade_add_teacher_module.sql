-- 增量添加「教师」与「教师任课」模块（不使用外键，关联由应用层维护）
USE smart_campus;

CREATE TABLE IF NOT EXISTS teacher (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    teacher_no      VARCHAR(32)  NOT NULL COMMENT '工号',
    name            VARCHAR(64)  NOT NULL,
    gender          VARCHAR(8)   NOT NULL DEFAULT '男',
    dept_group      VARCHAR(64)  DEFAULT NULL COMMENT '教研组/部门',
    title           VARCHAR(64)  DEFAULT NULL COMMENT '职称',
    hire_date       DATE         DEFAULT NULL COMMENT '入职日期',
    phone           VARCHAR(32)  DEFAULT NULL,
    status          VARCHAR(16)  NOT NULL DEFAULT '在职' COMMENT '在职/离职/停用',
    UNIQUE KEY uk_teacher_no (teacher_no),
    KEY idx_teacher_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教师档案';

-- 教师任课：一个教师可教多个班，按科目维度
CREATE TABLE IF NOT EXISTS teacher_teaching (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    teacher_id      BIGINT UNSIGNED NOT NULL,
    class_id        BIGINT UNSIGNED NOT NULL,
    subject_name    VARCHAR(64)  NOT NULL COMMENT '语文/数学/英语等',
    UNIQUE KEY uk_teacher_class_subject (teacher_id, class_id, subject_name),
    KEY idx_teaching_teacher (teacher_id),
    KEY idx_teaching_class (class_id),
    KEY idx_teaching_subject (subject_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教师任课关系';

