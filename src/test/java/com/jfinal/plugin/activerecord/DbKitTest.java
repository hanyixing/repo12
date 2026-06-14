package com.jfinal.plugin.activerecord;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/**
 * Unit tests for {@link DbKit}.
 */
class DbKitTest {

    @AfterEach
    void cleanup() {
        DbKit.removeConfig("testConfig");
        DbKit.removeConfig("testConfig2");
        DbKit.removeConfig(DbKit.MAIN_CONFIG_NAME);
    }

    private DataSource createH2DataSource() {
        org.h2.jdbcx.JdbcDataSource ds = new org.h2.jdbcx.JdbcDataSource();
        ds.setURL("jdbc:h2:mem:dbkittest_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
        ds.setUser("sa");
        ds.setPassword("");
        return ds;
    }

    @Test
    @DisplayName("MAIN_CONFIG_NAME is 'main'")
    void testMainConfigName() {
        assertEquals("main", DbKit.MAIN_CONFIG_NAME);
    }

    @Test
    @DisplayName("DEFAULT_TRANSACTION_LEVEL is REPEATABLE_READ")
    void testDefaultTransactionLevel() {
        assertEquals(Connection.TRANSACTION_REPEATABLE_READ, DbKit.DEFAULT_TRANSACTION_LEVEL);
    }

    @Test
    @DisplayName("DB_BATCH_COUNT is 1024")
    void testDbBatchCount() {
        assertEquals(1024, DbKit.DB_BATCH_COUNT);
    }

    @Test
    @DisplayName("NULL_PARA_ARRAY is empty array")
    void testNullParaArray() {
        assertNotNull(DbKit.NULL_PARA_ARRAY);
        assertEquals(0, DbKit.NULL_PARA_ARRAY.length);
    }

    @Test
    @DisplayName("addConfig with null throws IllegalArgumentException")
    void testAddConfigNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> DbKit.addConfig(null));
    }

    @Test
    @DisplayName("addConfig with duplicate name throws IllegalArgumentException")
    void testAddConfigDuplicateThrows() {
        DataSource ds = createH2DataSource();
        Config config1 = new Config("testConfig", ds, Connection.TRANSACTION_READ_COMMITTED);
        DbKit.addConfig(config1);

        Config config2 = new Config("testConfig", ds, Connection.TRANSACTION_READ_COMMITTED);
        assertThrows(IllegalArgumentException.class, () -> DbKit.addConfig(config2));
    }

    @Test
    @DisplayName("addConfig and getConfig by name")
    void testAddAndGetConfig() {
        DataSource ds = createH2DataSource();
        Config config = new Config("testConfig", ds, Connection.TRANSACTION_READ_COMMITTED);
        DbKit.addConfig(config);

        Config retrieved = DbKit.getConfig("testConfig");
        assertNotNull(retrieved);
        assertEquals("testConfig", retrieved.getName());
    }

    @Test
    @DisplayName("removeConfig removes and returns config")
    void testRemoveConfig() {
        DataSource ds = createH2DataSource();
        Config config = new Config("testConfig", ds, Connection.TRANSACTION_READ_COMMITTED);
        DbKit.addConfig(config);

        Config removed = DbKit.removeConfig("testConfig");
        assertNotNull(removed);
        assertNull(DbKit.getConfig("testConfig"));
    }

    @Test
    @DisplayName("getConfig returns null for nonexistent name")
    void testGetConfigNonexistent() {
        assertNull(DbKit.getConfig("nonexistent"));
    }

    @Test
    @DisplayName("getUsefulClass returns same class for normal class")
    void testGetUsefulClassNormal() {
        assertEquals(Model.class, DbKit.getUsefulClass(Model.class));
    }

    @Test
    @DisplayName("buildInSqlPara generates correct IN clause")
    void testBuildInSqlPara() {
        List<Object> paras = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        Object[] inParas = {1, 2, 3};

        DbKit.buildInSqlPara(paras, sb, inParas);

        assertEquals("(?,?,?)", sb.toString());
        assertEquals(3, paras.size());
        assertEquals(1, paras.get(0));
        assertEquals(2, paras.get(1));
        assertEquals(3, paras.get(2));
    }

    @Test
    @DisplayName("buildInSqlPara with single element")
    void testBuildInSqlParaSingle() {
        List<Object> paras = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        Object[] inParas = {42};

        DbKit.buildInSqlPara(paras, sb, inParas);

        assertEquals("(?)", sb.toString());
        assertEquals(1, paras.size());
    }

    @Test
    @DisplayName("adding main config sets DbKit.config")
    void testAddMainConfig() {
        DataSource ds = createH2DataSource();
        Config config = new Config(DbKit.MAIN_CONFIG_NAME, ds, Connection.TRANSACTION_READ_COMMITTED);
        DbKit.addConfig(config);

        assertNotNull(DbKit.getConfig());
        assertEquals(DbKit.MAIN_CONFIG_NAME, DbKit.getConfig().getName());
    }

    @Test
    @DisplayName("getConfigSet returns all configs")
    void testGetConfigSet() {
        DataSource ds = createH2DataSource();
        Config config1 = new Config("testConfig", ds, Connection.TRANSACTION_READ_COMMITTED);
        Config config2 = new Config("testConfig2", ds, Connection.TRANSACTION_READ_COMMITTED);
        DbKit.addConfig(config1);
        DbKit.addConfig(config2);

        assertTrue(DbKit.getConfigSet().size() >= 2);
    }
}
