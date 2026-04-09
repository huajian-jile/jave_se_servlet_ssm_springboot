package org.example.gui.dao;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {
    private final DataSource ds;

    public StudentDao(DataSource ds) {
        this.ds = ds;
    }

    public List<StudentRow> list() throws Exception {
        String sql = """
                select s.id, s.student_no, s.name, s.gender, s.enroll_year, s.class_id, c.class_name
                from student s
                left join class_info c on c.id = s.class_id
                order by s.id desc
                limit 500
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<StudentRow> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new StudentRow(
                        rs.getLong("id"),
                        rs.getString("student_no"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getInt("enroll_year"),
                        (Long) rs.getObject("class_id", Long.class),
                        rs.getString("class_name")
                ));
            }
            return out;
        }
    }

    public void insert(String studentNo, String name, String gender, int enrollYear, Long classId) throws Exception {
        String sql = """
                insert into student (student_no, name, gender, enroll_year, class_id, status)
                values (?, ?, ?, ?, ?, '在读')
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentNo);
            ps.setString(2, name);
            ps.setString(3, gender);
            ps.setInt(4, enrollYear);
            if (classId == null) ps.setObject(5, null);
            else ps.setLong(5, classId);
            ps.executeUpdate();
        }
    }

    public void update(long id, String studentNo, String name, String gender, int enrollYear, Long classId) throws Exception {
        String sql = """
                update student
                set student_no=?, name=?, gender=?, enroll_year=?, class_id=?
                where id=?
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentNo);
            ps.setString(2, name);
            ps.setString(3, gender);
            ps.setInt(4, enrollYear);
            if (classId == null) ps.setObject(5, null);
            else ps.setLong(5, classId);
            ps.setLong(6, id);
            ps.executeUpdate();
        }
    }

    public void delete(long id) throws Exception {
        String sql = "delete from student where id=?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public record StudentRow(long id, String studentNo, String name, String gender, int enrollYear, Long classId, String className) {}
}

