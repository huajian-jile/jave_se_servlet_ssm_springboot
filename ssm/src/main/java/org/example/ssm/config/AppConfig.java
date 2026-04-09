package org.example.ssm.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@ComponentScan(basePackages = "org.example.ssm")
@MapperScan(basePackages = "org.example.ssm.mapper")
@EnableTransactionManagement
public class AppConfig {
    @Bean
    public DataSource dataSource() {
        HikariConfig c = new HikariConfig();
        c.setJdbcUrl(env("JDBC_URL", "jdbc:mysql://localhost:3306/smart_campus?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true"));
        c.setUsername(env("JDBC_USER", "root"));
        c.setPassword(env("JDBC_PASSWORD", "root"));
        c.setMaximumPoolSize(10);
        c.setMinimumIdle(1);
        c.setPoolName("stage-ssm");
        return new HikariDataSource(c);
    }

    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource ds) throws Exception {
        SqlSessionFactoryBean b = new SqlSessionFactoryBean();
        b.setDataSource(ds);
        b.setTypeAliasesPackage("org.example.ssm.model");
        b.setMapperLocations(new PathMatchingResourcePatternResolver()
                .getResources("classpath*:mappers/*.xml"));
        return b.getObject();
    }

    @Bean
    public DataSourceTransactionManager txManager(DataSource ds) {
        return new DataSourceTransactionManager(ds);
    }

    private static String env(String k, String dft) {
        String v = System.getenv(k);
        return (v == null || v.isBlank()) ? dft : v;
    }
}
