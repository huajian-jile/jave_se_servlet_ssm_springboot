package org.example.gui.dao;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ClassDao {
    private final DataSource ds;

    public ClassDao(DataSource ds) {
        this.ds = ds;
    }

    public List<ClassRow> list() throws Exception {
        String sql = """
                select id, class_name, grade, head_teacher, room_location, capacity, status
                from class_info
                order by grade, class_name
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ClassRow> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new ClassRow(
                        rs.getLong("id"),
                        rs.getString("class_name"),
                        rs.getString("grade"),
                        rs.getString("head_teacher"),
                        rs.getString("room_location"),
                        rs.getInt("capacity"),
                        rs.getString("status")
                ));
            }
            return out;
        }
    }

    public void insert(String className, String grade, String headTeacher, String roomLocation, int capacity, String status) throws Exception {
        String sql = """
                insert into class_info (class_name, grade, head_teacher, room_location, capacity, status)
                values (?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, className);
            ps.setString(2, grade);
            ps.setString(3, emptyToNull(headTeacher));
            ps.setString(4, emptyToNull(roomLocation));
            ps.setInt(5, capacity);
            ps.setString(6, (status == null || status.isBlank()) ? "在读" : status.trim());
            ps.executeUpdate();
        }
    }

    public void update(long id, String className, String grade, String headTeacher, String roomLocation, int capacity, String status) throws Exception {
        String sql = """
                update class_info
                set class_name=?, grade=?, head_teacher=?, room_location=?, capacity=?, status=?
                where id=?
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, className);
            ps.setString(2, grade);
            ps.setString(3, emptyToNull(headTeacher));
            ps.setString(4, emptyToNull(roomLocation));
            ps.setInt(5, capacity);
            ps.setString(6, (status == null || status.isBlank()) ? "在读" : status.trim());
            ps.setLong(7, id);
            ps.executeUpdate();
        }
    }

    public void delete(long id) throws Exception {
        String sql = "delete from class_info where id=?";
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

    public record ClassRow(long id, String className, String grade, String headTeacher, String roomLocation, int capacity, String status) {}
}

