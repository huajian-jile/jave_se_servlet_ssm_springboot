package org.example.gui.dao;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ScoreDao {
    private final DataSource ds;

    public ScoreDao(DataSource ds) {
        this.ds = ds;
    }

    public List<ExamRow> listExams() throws Exception {
        String sql = "select id, exam_name, status from exam order by id desc";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ExamRow> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new ExamRow(rs.getLong("id"), rs.getString("exam_name"), rs.getString("status")));
            }
            return out;
        }
    }

    public List<SubjectRow> listSubjects(long examId) throws Exception {
        String sql = """
                select id, subject_name, full_score, weight
                from exam_subject
                where exam_id=?
                order by subject_name
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, examId);
            try (ResultSet rs = ps.executeQuery()) {
                List<SubjectRow> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new SubjectRow(
                            rs.getLong("id"),
                            rs.getString("subject_name"),
                            rs.getBigDecimal("full_score"),
                            rs.getBigDecimal("weight")
                    ));
                }
                return out;
            }
        }
    }

    public List<ScoreRow> listScores(long examSubjectId) throws Exception {
        String sql = """
                select s.id as studentId,
                       s.student_no as studentNo,
                       s.name as studentName,
                       sc.score_value as scoreValue
                from student s
                left join exam_score sc
                  on sc.student_id = s.id
                 and sc.exam_subject_id = ?
                order by s.student_no
                limit 500
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, examSubjectId);
            try (ResultSet rs = ps.executeQuery()) {
                List<ScoreRow> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new ScoreRow(
                            rs.getLong("studentId"),
                            rs.getString("studentNo"),
                            rs.getString("studentName"),
                            rs.getBigDecimal("scoreValue")
                    ));
                }
                return out;
            }
        }
    }

    public void upsertScore(long examSubjectId, long studentId, BigDecimal scoreValue) throws Exception {
        String sql = """
                insert into exam_score (exam_subject_id, student_id, score_value)
                values (?, ?, ?)
                on duplicate key update score_value = values(score_value)
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, examSubjectId);
            ps.setLong(2, studentId);
            ps.setBigDecimal(3, scoreValue);
            ps.executeUpdate();
        }
    }

    public void deleteScore(long examSubjectId, long studentId) throws Exception {
        String sql = "delete from exam_score where exam_subject_id=? and student_id=?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, examSubjectId);
            ps.setLong(2, studentId);
            ps.executeUpdate();
        }
    }

    public record ExamRow(long id, String examName, String status) {
        @Override public String toString() { return id + " - " + examName + " (" + status + ")"; }
    }
    public record SubjectRow(long id, String subjectName, BigDecimal fullScore, BigDecimal weight) {
        @Override public String toString() { return subjectName + " [满分 " + fullScore + ", 权重 " + weight + "]"; }
    }
    public record ScoreRow(long studentId, String studentNo, String studentName, BigDecimal scoreValue) {}
}

