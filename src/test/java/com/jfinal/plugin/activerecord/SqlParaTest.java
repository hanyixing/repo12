package com.jfinal.plugin.activerecord;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SqlPara}.
 */
class SqlParaTest {

    @Test
    @DisplayName("setSql and getSql")
    void testSetSql() {
        SqlPara sqlPara = new SqlPara();
        sqlPara.setSql("SELECT * FROM user");
        assertEquals("SELECT * FROM user", sqlPara.getSql());
    }

    @Test
    @DisplayName("addPara and getPara")
    void testAddPara() {
        SqlPara sqlPara = new SqlPara();
        sqlPara.addPara(1).addPara("hello");
        Object[] paras = sqlPara.getPara();
        assertEquals(2, paras.length);
        assertEquals(1, paras[0]);
        assertEquals("hello", paras[1]);
    }

    @Test
    @DisplayName("getPara returns empty array when no params")
    void testGetParaEmpty() {
        SqlPara sqlPara = new SqlPara();
        Object[] paras = sqlPara.getPara();
        assertSame(DbKit.NULL_PARA_ARRAY, paras);
    }

    @Test
    @DisplayName("clear resets sql and paras")
    void testClear() {
        SqlPara sqlPara = new SqlPara();
        sqlPara.setSql("SELECT 1").addPara("x");
        sqlPara.clear();

        assertNull(sqlPara.getSql());
        assertSame(DbKit.NULL_PARA_ARRAY, sqlPara.getPara());
    }

    @Test
    @DisplayName("fluent API returns same instance")
    void testFluentApi() {
        SqlPara sqlPara = new SqlPara();
        SqlPara result = sqlPara.setSql("SELECT 1");
        assertSame(sqlPara, result);

        result = sqlPara.addPara(1);
        assertSame(sqlPara, result);
    }

    @Test
    @DisplayName("toString contains sql and para info")
    void testToString() {
        SqlPara sqlPara = new SqlPara();
        sqlPara.setSql("SELECT * FROM user WHERE id = ?");
        sqlPara.addPara(42);

        String str = sqlPara.toString();
        assertNotNull(str);
        assertTrue(str.contains("SELECT * FROM user WHERE id = ?"));
    }

    @Test
    @DisplayName("multiple paras in order")
    void testMultipleParas() {
        SqlPara sqlPara = new SqlPara();
        sqlPara.addPara("Alice");
        sqlPara.addPara(25);
        sqlPara.addPara(true);

        Object[] paras = sqlPara.getPara();
        assertEquals(3, paras.length);
        assertEquals("Alice", paras[0]);
        assertEquals(25, paras[1]);
        assertEquals(true, paras[2]);
    }
}
