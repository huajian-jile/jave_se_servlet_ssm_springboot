package org.example.servlet.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public final class Db {
    private static volatile HikariDataSource ds;

    private Db() {}

    public static DataSource dataSource() {
        if (ds != null) return ds;
        synchronized (Db.class) {
            if (ds != null) return ds;
            HikariConfig c = new HikariConfig();
            c.setJdbcUrl(env("JDBC_URL", "jdbc:mysql://localhost:3306/smart_campus?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true"));
            c.setUsername(env("JDBC_USER", "root"));
            c.setPassword(env("JDBC_PASSWORD", "root"));
            c.setMaximumPoolSize(10);
            c.setMinimumIdle(1);
            c.setPoolName("stage-servlet");
            ds = new HikariDataSource(c);
            return ds;
        }
    }

    private static String env(String k, String dft) {
        String v = System.getenv(k);
        return (v == null || v.isBlank()) ? dft : v;
    }
}

