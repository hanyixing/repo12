package com.jfinal.plugin.activerecord;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

import java.sql.Connection;
import java.sql.Statement;
import javax.sql.DataSource;

/**
 * Shared base class for tests requiring H2 in-memory database.
 */
public abstract class H2TestBase {

    protected static DataSource dataSource;
    protected static ActiveRecordPlugin arp;

    @BeforeAll
    static void setupH2() throws Exception {
        org.h2.jdbcx.JdbcDataSource ds = new org.h2.jdbcx.JdbcDataSource();
        ds.setURL("jdbc:h2:mem:testdb_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1;MODE=MySQL;DATABASE_TO_LOWER=TRUE");
        ds.setUser("sa");
        ds.setPassword("");
        dataSource = ds;

        // Create tables
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE juser (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100), " +
                    "age INT, " +
                    "email VARCHAR(200)" +
                    ")");
            stmt.execute("CREATE TABLE blog (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "title VARCHAR(200), " +
                    "content VARCHAR(2000), " +
                    "user_id BIGINT" +
                    ")");
        }

        // Start ActiveRecordPlugin
        arp = new ActiveRecordPlugin(dataSource);
        arp.setDialect(new com.jfinal.plugin.activerecord.dialect.MysqlDialect());
        arp.setShowSql(false);
        arp.start();
    }

    @AfterAll
    static void teardownH2() {
        if (arp != null) {
            arp.stop();
        }
        DbKit.removeConfig(DbKit.MAIN_CONFIG_NAME);
    }
}
