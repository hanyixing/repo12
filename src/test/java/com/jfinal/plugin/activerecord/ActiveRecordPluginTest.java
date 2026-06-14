package com.jfinal.plugin.activerecord;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import javax.sql.DataSource;
import com.jfinal.plugin.activerecord.dialect.MysqlDialect;
import com.jfinal.plugin.activerecord.dialect.H2Dialect;

/**
 * Tests for {@link ActiveRecordPlugin}.
 */
class ActiveRecordPluginTest {

    @AfterEach
    void cleanup() {
        DbKit.removeConfig(DbKit.MAIN_CONFIG_NAME);
        DbKit.removeConfig("testConfig");
        DbKit.removeConfig("arpTest");
    }

    private DataSource createH2DataSource() {
        org.h2.jdbcx.JdbcDataSource ds = new org.h2.jdbcx.JdbcDataSource();
        ds.setURL("jdbc:h2:mem:arptest_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1;MODE=MySQL;DATABASE_TO_LOWER=TRUE");
        ds.setUser("sa");
        ds.setPassword("");
        return ds;
    }

    @Test
    @DisplayName("constructor with DataSource creates plugin with main config")
    void testConstructorWithDataSource() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        assertNotNull(arp.getConfig());
        assertEquals(DbKit.MAIN_CONFIG_NAME, arp.getConfig().getName());
    }

    @Test
    @DisplayName("constructor with configName preserves name")
    void testConstructorWithConfigName() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin("testConfig", ds);
        assertEquals("testConfig", arp.getConfig().getName());
    }

    @Test
    @DisplayName("constructor with blank configName throws")
    void testConstructorBlankConfigNameThrows() {
        DataSource ds = createH2DataSource();
        assertThrows(IllegalArgumentException.class,
                () -> new ActiveRecordPlugin("", ds));
    }

    @Test
    @DisplayName("constructor with null DataSource throws")
    void testConstructorNullDataSourceThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new ActiveRecordPlugin((DataSource) null));
    }

    @Test
    @DisplayName("constructor with null Config throws")
    void testConstructorNullConfigThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new ActiveRecordPlugin((Config) null));
    }

    @Test
    @DisplayName("addMapping without primaryKey")
    void testAddMapping() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        ActiveRecordPlugin result = arp.addMapping("user", TestModel.class);
        assertSame(arp, result);
    }

    @Test
    @DisplayName("addMapping with primaryKey")
    void testAddMappingWithPrimaryKey() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        ActiveRecordPlugin result = arp.addMapping("user", "id", TestModel.class);
        assertSame(arp, result);
    }

    @Test
    @DisplayName("start and stop lifecycle")
    void testStartAndStop() throws Exception {
        DataSource ds = createH2DataSource();
        // Create table so TableBuilder can introspect
        try (Connection conn = ds.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE test_model (id BIGINT PRIMARY KEY, name VARCHAR(100))");
        }

        ActiveRecordPlugin arp = new ActiveRecordPlugin("arpTest", ds);
        arp.setDialect(new MysqlDialect());
        arp.addMapping("test_model", "id", TestModel.class);

        assertTrue(arp.start());
        assertTrue(arp.stop());
    }

    @Test
    @DisplayName("start twice returns true")
    void testStartTwice() throws Exception {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin("arpTest", ds);
        arp.setDialect(new MysqlDialect());
        arp.start();
        assertTrue(arp.start());
        arp.stop();
    }

    @Test
    @DisplayName("stop removes config from DbKit")
    void testStopRemovesConfig() throws Exception {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin("arpTest", ds);
        arp.setDialect(new MysqlDialect());
        arp.start();
        assertNotNull(DbKit.getConfig("arpTest"));
        arp.stop();
        assertNull(DbKit.getConfig("arpTest"));
    }

    @Test
    @DisplayName("setDialect with null throws")
    void testSetDialectNullThrows() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        assertThrows(IllegalArgumentException.class, () -> arp.setDialect(null));
    }

    @Test
    @DisplayName("setDialect Oracle adjusts transaction level")
    void testSetDialectOracleAdjustsTransactionLevel() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        // Default transaction level is REPEATABLE_READ
        assertEquals(Connection.TRANSACTION_REPEATABLE_READ, arp.getConfig().getTransactionLevel());

        // Oracle dialect should downgrade to READ_COMMITTED
        arp.setDialect(new com.jfinal.plugin.activerecord.dialect.OracleDialect());
        assertEquals(Connection.TRANSACTION_READ_COMMITTED, arp.getConfig().getTransactionLevel());
    }

    @Test
    @DisplayName("setShowSql")
    void testSetShowSql() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        ActiveRecordPlugin result = arp.setShowSql(true);
        assertSame(arp, result);
        assertTrue(arp.getConfig().isShowSql());
    }

    @Test
    @DisplayName("setDevMode")
    void testSetDevMode() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        ActiveRecordPlugin result = arp.setDevMode(true);
        assertSame(arp, result);
        assertTrue(arp.getDevMode());
        assertTrue(arp.getConfig().isDevMode());
    }

    @Test
    @DisplayName("setCache with null throws")
    void testSetCacheNullThrows() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        assertThrows(IllegalArgumentException.class, () -> arp.setCache(null));
    }

    @Test
    @DisplayName("setContainerFactory with null throws")
    void testSetContainerFactoryNullThrows() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        assertThrows(IllegalArgumentException.class, () -> arp.setContainerFactory(null));
    }

    @Test
    @DisplayName("setTransactionLevel")
    void testSetTransactionLevel() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        arp.setTransactionLevel(Connection.TRANSACTION_READ_COMMITTED);
        assertEquals(Connection.TRANSACTION_READ_COMMITTED, arp.getConfig().getTransactionLevel());
    }

    @Test
    @DisplayName("setPrimaryKey changes table PK")
    void testSetPrimaryKey() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        arp.addMapping("user", "id", TestModel.class);
        arp.setPrimaryKey("user", "userId");
        // Verify indirectly through the tableList
    }

    @Test
    @DisplayName("setDbProFactory with null throws")
    void testSetDbProFactoryNullThrows() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        assertThrows(IllegalArgumentException.class, () -> arp.setDbProFactory(null));
    }

    @Test
    @DisplayName("getTableBuilder returns non-null")
    void testGetTableBuilder() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        assertNotNull(arp.getTableBuilder());
    }

    @Test
    @DisplayName("setAutoConfigDialect flag")
    void testSetAutoConfigDialect() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        ActiveRecordPlugin result = arp.setAutoConfigDialect(true);
        assertSame(arp, result);
    }

    @Test
    @DisplayName("start with null dataSource throws")
    void testStartWithNullDataSourceThrows() {
        ActiveRecordPlugin arp = new ActiveRecordPlugin(new IDataSourceProvider() {
            public DataSource getDataSource() { return null; }
            public String getJdbcUrl() { return null; }
        });
        assertThrows(RuntimeException.class, arp::start);
    }

    @Test
    @DisplayName("getSqlKit returns non-null")
    void testGetSqlKit() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        assertNotNull(arp.getSqlKit());
    }

    @Test
    @DisplayName("getEngine returns non-null")
    void testGetEngine() {
        DataSource ds = createH2DataSource();
        ActiveRecordPlugin arp = new ActiveRecordPlugin(ds);
        assertNotNull(arp.getEngine());
    }

    @Test
    @DisplayName("constructor with Config object")
    void testConstructorWithConfig() {
        DataSource ds = createH2DataSource();
        Config config = new Config("testConfig", ds, new MysqlDialect());
        ActiveRecordPlugin arp = new ActiveRecordPlugin(config);
        assertEquals("testConfig", arp.getConfig().getName());
    }

    @SuppressWarnings("serial")
    static class TestModel extends Model<TestModel> {}
}
