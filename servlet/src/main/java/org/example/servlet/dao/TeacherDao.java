package org.example.servlet.dao;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class TeacherDao {
    private final DataSource ds;

    public TeacherDao(DataSource ds) {
        this.ds = ds;
    }

    public List<TeacherRow> listAll() throws Exception {
        String sql = """
                select id, teacher_no, name, gender, dept_group, title, hire_date, phone, status
                from teacher
                order by id desc
                limit 200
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

    public void create(String teacherNo, String name, String gender, String deptGroup, String title, String phone) throws Exception {
        String sql = """
                insert into teacher (teacher_no, name, gender, dept_group, title, phone, status)
                values (?, ?, ?, ?, ?, ?, '在职')
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, teacherNo);
            ps.setString(2, name);
            ps.setString(3, gender);
            ps.setString(4, emptyToNull(deptGroup));
            ps.setString(5, emptyToNull(title));
            ps.setString(6, emptyToNull(phone));
            ps.executeUpdate();
        }
    }

    private static String emptyToNull(String s) {
        if (s == null) return null;
        String x = s.trim();
        return x.isBlank() ? null : x;
    }

    public record TeacherRow(
            long id,
            String teacherNo,
            String name,
            String gender,
            String deptGroup,
            String title,
            java.sql.Date hireDate,
            String phone,
            String status
    ) {}
}

