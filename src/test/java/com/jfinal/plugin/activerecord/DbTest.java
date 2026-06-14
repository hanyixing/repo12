package com.jfinal.plugin.activerecord;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Integration tests for {@link Db} using H2 in-memory database.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DbTest extends H2TestBase {

    @BeforeEach
    void cleanData() {
        Db.update("DELETE FROM juser");
        Db.update("DELETE FROM blog");
    }

    @Test
    @Order(1)
    @DisplayName("update: INSERT returns affected count")
    void testUpdateInsert() {
        int result = Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        assertEquals(1, result);
    }

    @Test
    @Order(2)
    @DisplayName("queryStr: returns string value")
    void testQueryStr() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        String name = Db.queryStr("SELECT name FROM juser WHERE age = ?", 25);
        assertEquals("Alice", name);
    }

    @Test
    @Order(3)
    @DisplayName("queryInt: returns integer value")
    void testQueryInt() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Integer age = Db.queryInt("SELECT age FROM juser WHERE name = ?", "Alice");
        assertEquals(25, age);
    }

    @Test
    @Order(4)
    @DisplayName("queryLong: returns long value")
    void testQueryLong() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Long id = Db.queryLong("SELECT id FROM juser WHERE name = ?", "Alice");
        assertNotNull(id);
        assertTrue(id > 0);
    }

    @Test
    @Order(5)
    @DisplayName("find: returns list of Records")
    void testFind() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Bob", 30);
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Carol", 35);

        List<Record> records = Db.find("SELECT * FROM juser");
        assertEquals(3, records.size());
    }

    @Test
    @Order(6)
    @DisplayName("findFirst: returns single Record")
    void testFindFirst() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Bob", 30);

        Record record = Db.findFirst("SELECT * FROM juser WHERE name = ?", "Alice");
        assertNotNull(record);
        assertEquals("Alice", record.getStr("name"));
        assertEquals(Integer.valueOf(25), record.getInt("age"));
    }

    @Test
    @Order(7)
    @DisplayName("findById: returns Record by primary key")
    void testFindById() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Long id = Db.queryLong("SELECT id FROM juser WHERE name = ?", "Alice");

        Record record = Db.findById("juser", id);
        assertNotNull(record);
        assertEquals("Alice", record.getStr("name"));
    }

    @Test
    @Order(8)
    @DisplayName("findById with explicit primary key")
    void testFindByIdWithPrimaryKey() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Long id = Db.queryLong("SELECT id FROM juser WHERE name = ?", "Alice");

        Record record = Db.findById("juser", "id", id);
        assertNotNull(record);
        assertEquals("Alice", record.getStr("name"));
    }

    @Test
    @Order(9)
    @DisplayName("deleteById: removes record")
    void testDeleteById() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Long id = Db.queryLong("SELECT id FROM juser WHERE name = ?", "Alice");

        boolean result = Db.deleteById("juser", id);
        assertTrue(result);

        Record deleted = Db.findById("juser", id);
        assertNull(deleted);
    }

    @Test
    @Order(10)
    @DisplayName("save Record: inserts new record")
    void testSaveRecord() {
        Record record = new Record();
        record.set("name", "Dave").set("age", 40);

        boolean result = Db.save("juser", record);
        assertTrue(result);

        Record found = Db.findFirst("SELECT * FROM juser WHERE name = ?", "Dave");
        assertNotNull(found);
        assertEquals(Integer.valueOf(40), found.getInt("age"));
    }

    @Test
    @Order(11)
    @DisplayName("update Record: updates existing record")
    void testUpdateRecord() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Long id = Db.queryLong("SELECT id FROM juser WHERE name = ?", "Alice");

        Record record = Db.findById("juser", id);
        record.set("age", 26);
        boolean result = Db.update("juser", record);
        assertTrue(result);

        Record updated = Db.findById("juser", id);
        assertEquals(Integer.valueOf(26), updated.getInt("age"));
    }

    @Test
    @Order(12)
    @DisplayName("paginate: returns correct page")
    void testPaginate() {
        for (int i = 1; i <= 15; i++) {
            Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "User" + i, 20 + i);
        }

        Page<Record> page = Db.paginate(1, 5, "SELECT *", "FROM juser ORDER BY id");
        assertEquals(5, page.getList().size());
        assertEquals(15, page.getTotalRow());
        assertEquals(3, page.getTotalPage());
        assertEquals(1, page.getPageNumber());
        assertEquals(5, page.getPageSize());
        assertTrue(page.isFirstPage());
        assertFalse(page.isLastPage());
    }

    @Test
    @Order(13)
    @DisplayName("paginate: page 2")
    void testPaginatePage2() {
        for (int i = 1; i <= 15; i++) {
            Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "User" + i, 20 + i);
        }

        Page<Record> page = Db.paginate(2, 5, "SELECT *", "FROM juser ORDER BY id");
        assertEquals(5, page.getList().size());
        assertEquals(2, page.getPageNumber());
    }

    @Test
    @Order(14)
    @DisplayName("tx: commit on return true")
    void testTxCommit() {
        boolean result = Db.tx(() -> {
            Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "TxUser", 99);
            return true;
        });
        assertTrue(result);

        Record found = Db.findFirst("SELECT * FROM juser WHERE name = ?", "TxUser");
        assertNotNull(found);
    }

    @Test
    @Order(15)
    @DisplayName("tx: rollback on return false")
    void testTxRollback() {
        boolean result = Db.tx(() -> {
            Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "RollbackUser", 99);
            return false;
        });
        assertFalse(result);

        Record found = Db.findFirst("SELECT * FROM juser WHERE name = ?", "RollbackUser");
        assertNull(found);
    }

    @Test
    @Order(16)
    @DisplayName("delete with SQL: returns affected count")
    void testDeleteSql() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Bob", 30);
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Carol", 35);

        int count = Db.delete("DELETE FROM juser WHERE age > ?", 28);
        assertEquals(2, count);
    }

    @Test
    @Order(17)
    @DisplayName("findAll: returns all records")
    void testFindAll() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Bob", 30);

        List<Record> all = Db.findAll("juser");
        assertEquals(2, all.size());
    }

    @Test
    @Order(18)
    @DisplayName("use with configName returns DbPro")
    void testUseConfigName() {
        DbPro dbPro = Db.use(DbKit.MAIN_CONFIG_NAME);
        assertNotNull(dbPro);
    }

    @Test
    @Order(19)
    @DisplayName("use with invalid configName throws")
    void testUseInvalidConfigNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> Db.use("nonexistent"));
    }

    @Test
    @Order(20)
    @DisplayName("queryFirst: returns first column value")
    void testQueryFirst() {
        Db.update("INSERT INTO juser(name, age) VALUES(?, ?)", "Alice", 25);
        Record record = Db.findFirst("SELECT * FROM juser WHERE name = ?", "Alice");
        assertNotNull(record);
        assertEquals("Alice", record.getStr("name"));
    }

    @Test
    @Order(21)
    @DisplayName("update with SQL only (no params)")
    void testUpdateNoParams() {
        Db.update("INSERT INTO juser(name, age) VALUES('NoPara', 50)");
        String name = Db.queryStr("SELECT name FROM juser WHERE age = 50");
        assertEquals("NoPara", name);
    }

    @Test
    @Order(22)
    @DisplayName("find with no results returns empty list")
    void testFindEmpty() {
        List<Record> records = Db.find("SELECT * FROM juser WHERE age > 999");
        assertNotNull(records);
        assertEquals(0, records.size());
    }
}
