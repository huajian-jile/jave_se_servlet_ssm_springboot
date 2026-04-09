package org.example.servlet.dao;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDao {
    private final DataSource ds;

    public UserDao(DataSource ds) {
        this.ds = ds;
    }

    public User findByUsernamePassword(String username, String password) throws Exception {
        String sql = """
                select u.id,
                       u.username,
                       u.real_name,
                       r.role_code,
                       r.role_name
                from sys_user u
                join sys_role r on r.id = u.role_id
                where u.username = ?
                  and u.password_plain = ?
                limit 1
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new User(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("real_name"),
                        rs.getString("role_code"),
                        rs.getString("role_name")
                );
            }
        }
    }

    public record User(long id, String username, String realName, String roleCode, String roleName) {}
}

