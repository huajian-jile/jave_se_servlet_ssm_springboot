package org.example.servlet.dao;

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

    public List<StudentRow> listTop50() throws Exception {
        String sql = """
                select s.id, s.student_no, s.name, s.gender, c.class_name
                from student s
                left join class_info c on c.id = s.class_id
                order by s.id
                limit 50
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
                        rs.getString("class_name")
                ));
            }
            return out;
        }
    }

    public record StudentRow(long id, String studentNo, String name, String gender, String className) {}
}

