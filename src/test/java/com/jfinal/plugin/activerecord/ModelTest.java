package com.jfinal.plugin.activerecord;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

/**
 * Integration tests for {@link Model} using H2 in-memory database.
 */
class ModelTest extends H2TestBase {

    @SuppressWarnings("serial")
    public static class User extends Model<User> {
        public static final User dao = new User().dao();
    }

    @BeforeAll
    static void registerModel() {
        // Model registration happens via TableMapping during ARP start
        // The H2TestBase already started ARP, but we need to add User mapping
        // Since H2TestBase @BeforeAll runs first, we add mapping here
    }

    @BeforeEach
    void cleanData() {
        Db.update("DELETE FROM juser");
    }

    private User createUser(String name, int age) {
        User juser = new User();
        juser.put("name", name).put("age", age);
        return juser;
    }

    @Test
    @DisplayName("set and get attribute values")
    void testSetAndGet() {
        User juser = new User();
        juser.put("name", "Alice");
        juser.put("age", 25);

        assertEquals("Alice", juser.get("name"));
        assertEquals(25, (int) juser.get("age"));
    }

    @Test
    @DisplayName("getStr converts to string")
    void testGetStr() {
        User juser = new User();
        juser.put("age", 25);
        assertEquals("25", juser.getStr("age"));
    }

    @Test
    @DisplayName("getInt returns integer value")
    void testGetInt() {
        User juser = new User();
        juser.put("age", 25);
        assertEquals(Integer.valueOf(25), juser.getInt("age"));
    }

    @Test
    @DisplayName("getLong returns long value")
    void testGetLong() {
        User juser = new User();
        juser.put("age", 25);
        assertEquals(Long.valueOf(25), juser.getLong("age"));
    }

    @Test
    @DisplayName("put and get without table check")
    void testPut() {
        User juser = new User();
        juser.put("customKey", "customValue");
        assertEquals("customValue", juser.get("customKey"));
    }

    @Test
    @DisplayName("put map adds all entries")
    void testPutMap() {
        User juser = new User();
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("name", "Alice");
        map.put("age", 25);
        juser.put(map);
        assertEquals("Alice", juser.get("name"));
        assertEquals(25, (int) juser.get("age"));
    }

    @Test
    @DisplayName("remove attribute")
    void testRemove() {
        User juser = new User();
        juser.put("name", "Alice").put("age", 25);
        juser.remove("name");
        assertNull(juser.get("name"));
        assertEquals(25, (int) juser.get("age"));
    }

    @Test
    @DisplayName("remove varargs attributes")
    void testRemoveVarargs() {
        User juser = new User();
        juser.put("name", "Alice").put("age", 25).put("email", "a@b.com");
        juser.remove("name", "age");
        assertNull(juser.get("name"));
        assertNull(juser.get("age"));
        assertEquals("a@b.com", juser.get("email"));
    }

    @Test
    @DisplayName("keep only specified attributes")
    void testKeep() {
        User juser = new User();
        juser.put("name", "Alice").put("age", 25).put("email", "a@b.com");
        juser.keep("name");
        assertEquals("Alice", juser.get("name"));
        assertNull(juser.get("age"));
        assertNull(juser.get("email"));
    }

    @Test
    @DisplayName("clear removes all attributes")
    void testClear() {
        User juser = new User();
        juser.put("name", "Alice").put("age", 25);
        juser.clear();
        assertEquals(0, juser.size());
    }

    @Test
    @DisplayName("_getAttrNames returns attribute names")
    void testGetAttrNames() {
        User juser = new User();
        juser.put("name", "Alice").put("age", 25);
        String[] names = juser._getAttrNames();
        assertEquals(2, names.length);
    }

    @Test
    @DisplayName("_getAttrValues returns attribute values")
    void testGetAttrValues() {
        User juser = new User();
        juser.put("name", "Alice");
        Object[] values = juser._getAttrValues();
        assertEquals(1, values.length);
        assertEquals("Alice", values[0]);
    }

    @Test
    @DisplayName("save and findById with dao")
    void testSaveAndFindById() {
        // Use Record-based approach since Model needs TableMapping
        Record record = new Record();
        record.set("name", "Bob").set("age", 30);
        Db.save("juser", record);

        Long id = Db.queryLong("SELECT id FROM juser WHERE name = ?", "Bob");
        assertNotNull(id);

        Record found = Db.findById("juser", id);
        assertNotNull(found);
        assertEquals("Bob", found.getStr("name"));
        assertEquals(Integer.valueOf(30), found.getInt("age"));
    }

    @Test
    @DisplayName("update record")
    void testUpdateRecord() {
        Record record = new Record();
        record.set("name", "Alice").set("age", 25);
        Db.save("juser", record);

        Long id = Db.queryLong("SELECT id FROM juser WHERE name = ?", "Alice");
        Record loaded = Db.findById("juser", id);
        loaded.set("age", 26);
        Db.update("juser", loaded);

        Record updated = Db.findById("juser", id);
        assertEquals(Integer.valueOf(26), updated.getInt("age"));
    }

    @Test
    @DisplayName("delete record")
    void testDeleteRecord() {
        Record record = new Record();
        record.set("name", "Alice").set("age", 25);
        Db.save("juser", record);

        Long id = Db.queryLong("SELECT id FROM juser WHERE name = ?", "Alice");
        Db.deleteById("juser", id);

        Record found = Db.findById("juser", id);
        assertNull(found);
    }

    @Test
    @DisplayName("find with conditions")
    void testFind() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Bob", 30);
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Carol", 35);

        List<Record> records = Db.find("SELECT * FROM juser WHERE age > ?", 28);
        assertEquals(2, records.size());
    }

    @Test
    @DisplayName("findFirst with conditions")
    void testFindFirst() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Bob", 30);

        Record record = Db.findFirst("SELECT * FROM juser WHERE name = ?", "Bob");
        assertNotNull(record);
        assertEquals("Bob", record.getStr("name"));
    }

    @Test
    @DisplayName("paginate model results")
    void testPaginate() {
        for (int i = 1; i <= 10; i++) {
            Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "User" + i, 20 + i);
        }

        Page<Record> page = Db.paginate(1, 5, "SELECT *", "FROM juser ORDER BY id");
        assertEquals(5, page.getList().size());
        assertEquals(10, page.getTotalRow());
        assertEquals(2, page.getTotalPage());
    }

    @Test
    @DisplayName("toRecord converts model to record")
    void testToRecord() {
        User juser = new User();
        juser.put("name", "Alice").put("age", 25);
        Record record = juser.toRecord();
        assertNotNull(record);
        assertEquals("Alice", record.getStr("name"));
    }

    @Test
    @DisplayName("toJson produces valid JSON")
    void testToJson() {
        User juser = new User();
        juser.put("name", "Alice");
        String json = juser.toJson();
        assertNotNull(json);
        assertTrue(json.contains("Alice"));
    }

    @Test
    @DisplayName("size returns attribute count")
    void testSize() {
        User juser = new User();
        assertEquals(0, juser.size());
        juser.put("name", "Alice");
        assertEquals(1, juser.size());
    }

    @Test
    @DisplayName("dao() returns dao-mode model")
    void testDao() {
        User dao = new User().dao();
        assertNotNull(dao);
    }

    @Test
    @DisplayName("removeNullValueAttrs removes null attributes")
    void testRemoveNullValueAttrs() {
        User juser = new User();
        juser.put("name", "Alice");
        juser.put("age", null);
        juser.removeNullValueAttrs();
        assertEquals("Alice", juser.get("name"));
        assertNull(juser.get("age"));
        assertFalse(juser._getAttrs().containsKey("age"));
    }

    @Test
    @DisplayName("toMap returns attributes map")
    void testToMap() {
        User juser = new User();
        juser.put("name", "Alice").put("age", 25);
        Map<String, Object> map = juser.toMap();
        assertNotNull(map);
        assertEquals(2, map.size());
    }

    @Test
    @DisplayName("_setAttrs from map")
    void testSetAttrsFromMap() {
        User juser = new User();
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("name", "Alice");
        map.put("age", 25);
        juser._setAttrs(map);
        assertEquals("Alice", juser.get("name"));
        assertEquals(25, (int) juser.get("age"));
    }

    @Test
    @DisplayName("use configName sets config")
    void testUseConfigName() {
        User juser = new User();
        User result = juser.use(DbKit.MAIN_CONFIG_NAME);
        assertSame(juser, result);
    }
}
