package org.example.gui.dao;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class TeacherDao {
    private final DataSource ds;

    public TeacherDao(DataSource ds) {
        this.ds = ds;
    }

    public List<TeacherRow> list() throws Exception {
        String sql = """
                select id, teacher_no, name, gender, dept_group, title, hire_date, phone, status
                from teacher
                order by id desc
                limit 500
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<TeacherRow> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new TeacherRow(
                        rs.getLong("id"),
                        rs.getString("teacher_no"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getString("dept_group"),
                        rs.getString("title"),
                        rs.getDate("hire_date"),
                        rs.getString("phone"),
                        rs.getString("status")
                ));
            }
            return out;
        }
    }

    public void insert(String teacherNo, String name, String gender, String deptGroup, String title, Date hireDate, String phone, String status) throws Exception {
        String sql = """
                insert into teacher (teacher_no, name, gender, dept_group, title, hire_date, phone, status)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, teacherNo);
            ps.setString(2, name);
            ps.setString(3, (gender == null || gender.isBlank()) ? "男" : gender.trim());
            ps.setString(4, emptyToNull(deptGroup));
            ps.setString(5, emptyToNull(title));
            ps.setDate(6, hireDate);
            ps.setString(7, emptyToNull(phone));
            ps.setString(8, (status == null || status.isBlank()) ? "在职" : status.trim());
            ps.executeUpdate();
        }
    }

    public void update(long id, String teacherNo, String name, String gender, String deptGroup, String title, Date hireDate, String phone, String status) throws Exception {
        String sql = """
                update teacher
                set teacher_no=?, name=?, gender=?, dept_group=?, title=?, hire_date=?, phone=?, status=?
                where id=?
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, teacherNo);
            ps.setString(2, name);
            ps.setString(3, (gender == null || gender.isBlank()) ? "男" : gender.trim());
            ps.setString(4, emptyToNull(deptGroup));
            ps.setString(5, emptyToNull(title));
            ps.setDate(6, hireDate);
            ps.setString(7, emptyToNull(phone));
            ps.setString(8, (status == null || status.isBlank()) ? "在职" : status.trim());
            ps.setLong(9, id);
            ps.executeUpdate();
        }
    }

    public void delete(long id) throws Exception {
        String sql = "delete from teacher where id=?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private static String emptyToNull(String s) {
        if (s == null) return null;
        String x = s.trim();
        return x.isBlank() ? null : x;
    }

    public record TeacherRow(long id, String teacherNo, String name, String gender, String deptGroup, String title, Date hireDate, String phone, String status) {}
}

