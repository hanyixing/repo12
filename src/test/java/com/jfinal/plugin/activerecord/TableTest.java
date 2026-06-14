package com.jfinal.plugin.activerecord;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for {@link Table}.
 */
class TableTest {

    @SuppressWarnings("serial")
    static class TestModel extends Model<TestModel> {}

    @Test
    @DisplayName("constructor with name and model class")
    void testConstructorNameAndModel() {
        Table table = new Table("user", TestModel.class);
        assertEquals("user", table.getName());
        assertEquals(TestModel.class, table.getModelClass());
    }

    @Test
    @DisplayName("constructor trims table name")
    void testConstructorTrimsName() {
        Table table = new Table("  user  ", TestModel.class);
        assertEquals("user", table.getName());
    }

    @Test
    @DisplayName("constructor with primary key")
    void testConstructorWithPrimaryKey() {
        Table table = new Table("user", "id", TestModel.class);
        assertEquals("user", table.getName());
        assertArrayEquals(new String[]{"id"}, table.getPrimaryKey());
    }

    @Test
    @DisplayName("composite primary key is split correctly")
    void testCompositePrimaryKey() {
        Table table = new Table("user_role", "user_id, role_id", TestModel.class);
        String[] pk = table.getPrimaryKey();
        assertEquals(2, pk.length);
        assertEquals("user_id", pk[0]);
        assertEquals("role_id", pk[1]);
    }

    @Test
    @DisplayName("blank table name throws IllegalArgumentException")
    void testBlankNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Table("", TestModel.class));
        assertThrows(IllegalArgumentException.class, () -> new Table("  ", TestModel.class));
    }

    @Test
    @DisplayName("null model class throws IllegalArgumentException")
    void testNullModelClassThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Table("user", null));
    }

    @Test
    @DisplayName("blank primary key throws IllegalArgumentException")
    void testBlankPrimaryKeyThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Table("user", "", TestModel.class));
    }

    @Test
    @DisplayName("null primary key throws IllegalArgumentException")
    void testNullPrimaryKeyThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Table("user", (String) null, TestModel.class));
    }

    @Test
    @DisplayName("setColumnTypeMap and getColumnType work")
    void testSetColumnTypeMap() {
        Table table = new Table("user", TestModel.class);
        Map<String, Class<?>> typeMap = new HashMap<>();
        typeMap.put("id", Long.class);
        typeMap.put("name", String.class);
        table.setColumnTypeMap(typeMap);

        assertEquals(Long.class, table.getColumnType("id"));
        assertEquals(String.class, table.getColumnType("name"));
    }

    @Test
    @DisplayName("hasColumnLabel returns true for existing column")
    void testHasColumnLabel() {
        Table table = new Table("user", TestModel.class);
        Map<String, Class<?>> typeMap = new HashMap<>();
        typeMap.put("id", Long.class);
        table.setColumnTypeMap(typeMap);

        assertTrue(table.hasColumnLabel("id"));
    }

    @Test
    @DisplayName("hasColumnLabel returns false for missing column")
    void testHasColumnLabelMissing() {
        Table table = new Table("user", TestModel.class);
        Map<String, Class<?>> typeMap = new HashMap<>();
        table.setColumnTypeMap(typeMap);

        assertFalse(table.hasColumnLabel("nonexistent"));
    }

    @Test
    @DisplayName("hasColumnLabel returns false for null")
    void testHasColumnLabelNull() {
        Table table = new Table("user", TestModel.class);
        Map<String, Class<?>> typeMap = new HashMap<>();
        table.setColumnTypeMap(typeMap);

        assertFalse(table.hasColumnLabel(null));
    }

    @Test
    @DisplayName("getColumnTypeMap returns unmodifiable map")
    void testGetColumnTypeMapUnmodifiable() {
        Table table = new Table("user", TestModel.class);
        Map<String, Class<?>> typeMap = new HashMap<>();
        typeMap.put("id", Long.class);
        table.setColumnTypeMap(typeMap);

        Map<String, Class<?>> returned = table.getColumnTypeMap();
        assertThrows(UnsupportedOperationException.class, () -> returned.put("new", String.class));
    }

    @Test
    @DisplayName("getColumnNameSet returns correct set")
    void testGetColumnNameSet() {
        Table table = new Table("user", TestModel.class);
        Map<String, Class<?>> typeMap = new HashMap<>();
        typeMap.put("id", Long.class);
        typeMap.put("name", String.class);
        table.setColumnTypeMap(typeMap);

        assertEquals(2, table.getColumnNameSet().size());
        assertTrue(table.getColumnNameSet().contains("id"));
        assertTrue(table.getColumnNameSet().contains("name"));
    }

    @Test
    @DisplayName("setColumnType adds column type")
    void testSetColumnType() {
        Table table = new Table("user", TestModel.class);
        Map<String, Class<?>> typeMap = new HashMap<>();
        table.setColumnTypeMap(typeMap);

        table.setColumnType("email", String.class);
        assertEquals(String.class, table.getColumnType("email"));
    }

    @Test
    @DisplayName("setColumnTypeMap with null throws")
    void testSetColumnTypeMapNull() {
        Table table = new Table("user", TestModel.class);
        assertThrows(IllegalArgumentException.class, () -> table.setColumnTypeMap(null));
    }

    @Test
    @DisplayName("getModelClass returns correct class")
    void testGetModelClass() {
        Table table = new Table("user", TestModel.class);
        assertEquals(TestModel.class, table.getModelClass());
    }
}
