package com.jfinal.plugin.activerecord;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for {@link Record}.
 */
class RecordTest {

    @Test
    @DisplayName("set and get basic value")
    void testSetAndGet() {
        Record record = new Record();
        record.set("name", "Alice");
        assertEquals("Alice", record.get("name"));
    }

    @Test
    @DisplayName("get with default value returns default when null")
    void testGetWithDefault() {
        Record record = new Record();
        assertEquals("default", record.get("missing", "default"));
    }

    @Test
    @DisplayName("get with default value returns actual when present")
    void testGetWithDefaultPresent() {
        Record record = new Record();
        record.set("name", "Bob");
        assertEquals("Bob", record.get("name", "default"));
    }

    @Test
    @DisplayName("getStr converts to string")
    void testGetStr() {
        Record record = new Record();
        record.set("age", 25);
        assertEquals("25", record.getStr("age"));
    }

    @Test
    @DisplayName("getStr returns null for missing column")
    void testGetStrNull() {
        Record record = new Record();
        assertNull(record.getStr("missing"));
    }

    @Test
    @DisplayName("getInt converts string to int")
    void testGetInt() {
        Record record = new Record();
        record.set("age", "25");
        assertEquals(Integer.valueOf(25), record.getInt("age"));
    }

    @Test
    @DisplayName("getInt returns integer value")
    void testGetIntDirect() {
        Record record = new Record();
        record.set("age", 25);
        assertEquals(Integer.valueOf(25), record.getInt("age"));
    }

    @Test
    @DisplayName("getLong converts to long")
    void testGetLong() {
        Record record = new Record();
        record.set("count", 123456789L);
        assertEquals(Long.valueOf(123456789L), record.getLong("count"));
    }

    @Test
    @DisplayName("getDouble converts to double")
    void testGetDouble() {
        Record record = new Record();
        record.set("price", 19.99);
        assertEquals(Double.valueOf(19.99), record.getDouble("price"));
    }

    @Test
    @DisplayName("getFloat converts to float")
    void testGetFloat() {
        Record record = new Record();
        record.set("rate", 3.14f);
        assertEquals(Float.valueOf(3.14f), record.getFloat("rate"));
    }

    @Test
    @DisplayName("getBoolean returns boolean value")
    void testGetBoolean() {
        Record record = new Record();
        record.set("active", true);
        assertEquals(Boolean.TRUE, record.getBoolean("active"));
    }

    @Test
    @DisplayName("getBigDecimal converts to BigDecimal")
    void testGetBigDecimal() {
        Record record = new Record();
        record.set("amount", new BigDecimal("99.99"));
        assertEquals(new BigDecimal("99.99"), record.getBigDecimal("amount"));
    }

    @Test
    @DisplayName("getBigInteger from BigInteger")
    void testGetBigInteger() {
        Record record = new Record();
        record.set("bigId", BigInteger.valueOf(999));
        assertEquals(BigInteger.valueOf(999), record.getBigInteger("bigId"));
    }

    @Test
    @DisplayName("getBigInteger from BigDecimal converts correctly")
    void testGetBigIntegerFromBigDecimal() {
        Record record = new Record();
        record.set("bigId", new BigDecimal("12345"));
        assertEquals(BigInteger.valueOf(12345), record.getBigInteger("bigId"));
    }

    @Test
    @DisplayName("getBigInteger from Number converts correctly")
    void testGetBigIntegerFromNumber() {
        Record record = new Record();
        record.set("bigId", 42L);
        assertEquals(BigInteger.valueOf(42), record.getBigInteger("bigId"));
    }

    @Test
    @DisplayName("get with converter function")
    void testGetWithConverter() {
        Record record = new Record();
        record.set("age", 25);
        String result = record.get("age", Object::toString);
        assertEquals("25", result);
    }

    @Test
    @DisplayName("get with converter returns null for missing column")
    void testGetWithConverterNull() {
        Record record = new Record();
        String result = record.get("missing", Object::toString);
        assertNull(result);
    }

    @Test
    @DisplayName("get with default and converter")
    void testGetWithDefaultAndConverter() {
        Record record = new Record();
        record.set("age", 25);
        String result = record.get("age", "default", Object::toString);
        assertEquals("25", result);
    }

    @Test
    @DisplayName("get with default and converter returns default when null")
    void testGetWithDefaultAndConverterNull() {
        Record record = new Record();
        String result = record.get("missing", "fallback", Object::toString);
        assertEquals("fallback", result);
    }

    @Test
    @DisplayName("remove single column")
    void testRemove() {
        Record record = new Record();
        record.set("a", 1).set("b", 2);
        record.remove("a");
        assertNull(record.get("a"));
        assertEquals(2, (int) record.get("b"));
    }

    @Test
    @DisplayName("remove varargs columns")
    void testRemoveVarargs() {
        Record record = new Record();
        record.set("a", 1).set("b", 2).set("c", 3);
        record.remove("a", "b");
        assertNull(record.get("a"));
        assertNull(record.get("b"));
        assertEquals(3, (int) record.get("c"));
    }

    @Test
    @DisplayName("keep single column")
    void testKeep() {
        Record record = new Record();
        record.set("a", 1).set("b", 2);
        record.keep("a");
        assertEquals(1, (int) record.get("a"));
        assertNull(record.get("b"));
    }

    @Test
    @DisplayName("keep varargs columns")
    void testKeepVarargs() {
        Record record = new Record();
        record.set("a", 1).set("b", 2).set("c", 3);
        record.keep("a", "b");
        assertEquals(1, (int) record.get("a"));
        assertEquals(2, (int) record.get("b"));
        assertNull(record.get("c"));
    }

    @Test
    @DisplayName("keep with nonexistent column clears all")
    void testKeepNonexistent() {
        Record record = new Record();
        record.set("a", 1).set("b", 2);
        record.keep("z");
        assertNull(record.get("a"));
        assertNull(record.get("b"));
    }

    @Test
    @DisplayName("clear removes all columns")
    void testClear() {
        Record record = new Record();
        record.set("a", 1).set("b", 2);
        record.clear();
        assertEquals(0, record.size());
    }

    @Test
    @DisplayName("setColumns from map")
    void testSetColumnsMap() {
        Record record = new Record();
        Map<String, Object> map = new HashMap<>();
        map.put("x", 10);
        map.put("y", 20);
        record.setColumns(map);
        assertEquals(10, (int) record.get("x"));
        assertEquals(20, (int) record.get("y"));
    }

    @Test
    @DisplayName("setColumns from another record")
    void testSetColumnsRecord() {
        Record source = new Record();
        source.set("a", 1).set("b", 2);

        Record target = new Record();
        target.setColumns(source);
        assertEquals(1, (int) target.get("a"));
        assertEquals(2, (int) target.get("b"));
    }

    @Test
    @DisplayName("removeNullValueColumns removes nulls")
    void testRemoveNullValueColumns() {
        Record record = new Record();
        record.set("a", 1).set("b", null).set("c", "hello");
        record.removeNullValueColumns();
        assertEquals(1, (int) record.get("a"));
        assertNull(record.get("b"));
        assertFalse(record.getColumns().containsKey("b"));
        assertEquals("hello", record.get("c"));
    }

    @Test
    @DisplayName("getColumnNames returns correct names")
    void testGetColumnNames() {
        Record record = new Record();
        record.set("name", "Alice").set("age", 25);
        String[] names = record.getColumnNames();
        assertEquals(2, names.length);
    }

    @Test
    @DisplayName("getColumnValues returns correct values")
    void testGetColumnValues() {
        Record record = new Record();
        record.set("name", "Alice");
        Object[] values = record.getColumnValues();
        assertEquals(1, values.length);
        assertEquals("Alice", values[0]);
    }

    @Test
    @DisplayName("size returns column count")
    void testSize() {
        Record record = new Record();
        assertEquals(0, record.size());
        record.set("a", 1);
        assertEquals(1, record.size());
        record.set("b", 2);
        assertEquals(2, record.size());
    }

    @Test
    @DisplayName("equals returns true for same data")
    void testEquals() {
        Record r1 = new Record();
        r1.set("a", 1).set("b", 2);

        Record r2 = new Record();
        r2.set("a", 1).set("b", 2);

        assertEquals(r1, r2);
    }

    @Test
    @DisplayName("equals returns false for different data")
    void testNotEquals() {
        Record r1 = new Record();
        r1.set("a", 1);

        Record r2 = new Record();
        r2.set("a", 2);

        assertNotEquals(r1, r2);
    }

    @Test
    @DisplayName("equals returns true for same object")
    void testEqualsSameObject() {
        Record r = new Record();
        r.set("a", 1);
        assertEquals(r, r);
    }

    @Test
    @DisplayName("equals returns false for non-Record")
    void testEqualsNonRecord() {
        Record r = new Record();
        assertNotEquals(r, "string");
    }

    @Test
    @DisplayName("hashCode is consistent with equals")
    void testHashCode() {
        Record r1 = new Record();
        r1.set("a", 1).set("b", 2);

        Record r2 = new Record();
        r2.set("a", 1).set("b", 2);

        assertEquals(r1.hashCode(), r2.hashCode());
    }

    @Test
    @DisplayName("toJson produces valid JSON string")
    void testToJson() {
        Record record = new Record();
        record.set("name", "Alice").set("age", 25);
        String json = record.toJson();
        assertNotNull(json);
        assertTrue(json.contains("name"));
        assertTrue(json.contains("Alice"));
    }

    @Test
    @DisplayName("toString contains data")
    void testToString() {
        Record record = new Record();
        record.set("name", "Alice");
        String str = record.toString();
        assertNotNull(str);
        assertTrue(str.contains("name"));
        assertTrue(str.contains("Alice"));
    }

    @Test
    @DisplayName("put adds entries from map")
    void testPutMap() {
        Record record = new Record();
        Map<String, Object> map = new HashMap<>();
        map.put("x", 10);
        map.put("y", 20);
        record.put(map);
        assertEquals(10, (int) record.get("x"));
        assertEquals(20, (int) record.get("y"));
    }

    @Test
    @DisplayName("put adds single entry")
    void testPutKeyValue() {
        Record record = new Record();
        record.put("key", "value");
        assertEquals("value", record.get("key"));
    }

    @Test
    @DisplayName("getObject returns raw object")
    void testGetObject() {
        Record record = new Record();
        record.set("data", 42);
        assertEquals(42, record.getObject("data"));
    }

    @Test
    @DisplayName("getObject with default returns default when null")
    void testGetObjectDefault() {
        Record record = new Record();
        assertEquals("default", record.getObject("missing", "default"));
    }

    @Test
    @DisplayName("getNumber returns Number type")
    void testGetNumber() {
        Record record = new Record();
        record.set("val", 42);
        assertEquals(42, record.getNumber("val").intValue());
    }

    @Test
    @DisplayName("getShort converts correctly")
    void testGetShort() {
        Record record = new Record();
        record.set("val", (short) 5);
        assertEquals(Short.valueOf((short) 5), record.getShort("val"));
    }

    @Test
    @DisplayName("toMap returns columns map")
    void testToMap() {
        Record record = new Record();
        record.set("a", 1).set("b", 2);
        Map<String, Object> map = record.toMap();
        assertNotNull(map);
        assertEquals(2, map.size());
        assertEquals(1, map.get("a"));
    }
}
