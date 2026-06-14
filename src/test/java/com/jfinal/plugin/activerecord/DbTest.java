package com.jfinal.plugin.activerecord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jfinal.plugin.activerecord.dialect.H2Dialect;

/**
 * 针对 Db 静态门面的集成测试，使用 H2 内存数据库。
 *
 * Db 是基于私有 DbPro MAIN 的静态门面，仅当名为 "main" 的 ActiveRecordPlugin
 * 启动时 MAIN 才会被初始化，因此本测试需要真实启动一个基于 H2 的插件。
 */
public class DbTest {

	private static ActiveRecordPlugin arp;

	@BeforeAll
	public static void setUp() {
		DbKit.removeConfig("main");	// 防御性清理

		JdbcDataSource ds = new JdbcDataSource();
		// DATABASE_TO_LOWER=TRUE 使未加引号的标识符为小写，便于以小写列名读写（与 MySQL 习惯一致）
		ds.setURL("jdbc:h2:mem:dbtest;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
		ds.setUser("sa");
		ds.setPassword("");

		arp = new ActiveRecordPlugin("main", ds).setDialect(new H2Dialect());
		arp.start();

		Db.update("create table USER_TBL (id bigint auto_increment primary key, name varchar(50), age int)");
	}

	@AfterAll
	public static void tearDown() {
		if (arp != null) {
			arp.stop();
		}
	}

	@BeforeEach
	public void clean() {
		Db.update("delete from USER_TBL");
	}

	@Test
	public void save_andFindById() {
		Record r = new Record().set("name", "Tom").set("age", 20);
		assertTrue(Db.save("USER_TBL", r), "save 应成功");

		Object id = r.get("id");
		assertNotNull(id, "save 后应回填自增主键");

		Record loaded = Db.findById("USER_TBL", id);
		assertNotNull(loaded);
		assertEquals("Tom", loaded.getStr("name"));
		assertEquals(Integer.valueOf(20), loaded.getInt("age"));
	}

	@Test
	public void find_andFindFirst() {
		Db.save("USER_TBL", new Record().set("name", "A").set("age", 10));
		Db.save("USER_TBL", new Record().set("name", "B").set("age", 11));

		List<Record> list = Db.find("select * from USER_TBL order by age");
		assertEquals(2, list.size());

		Record first = Db.findFirst("select * from USER_TBL order by age desc");
		assertNotNull(first);
		assertEquals("B", first.getStr("name"));
	}

	@Test
	public void queryColumn_count_andQueryInt() {
		Db.save("USER_TBL", new Record().set("name", "A").set("age", 30));
		Db.save("USER_TBL", new Record().set("name", "B").set("age", 40));

		// count(*) 在 H2 下返回 BIGINT，使用 queryColumn 接收为 Long
		Long count = Db.queryColumn("select count(*) from USER_TBL");
		assertEquals(Long.valueOf(2L), count);

		// 普通 int 列使用 queryInt
		Integer age = Db.queryInt("select age from USER_TBL where name = ?", "A");
		assertEquals(Integer.valueOf(30), age);
	}

	@Test
	public void update_record() {
		Record r = new Record().set("name", "Old").set("age", 1);
		Db.save("USER_TBL", r);
		Object id = r.get("id");

		Record toUpdate = new Record().set("id", id).set("name", "New");
		assertTrue(Db.update("USER_TBL", toUpdate), "update 应成功");

		Record loaded = Db.findById("USER_TBL", id);
		assertEquals("New", loaded.getStr("name"));
	}

	@Test
	public void deleteById_removesRow() {
		Record r = new Record().set("name", "DeleteMe").set("age", 1);
		Db.save("USER_TBL", r);
		Object id = r.get("id");

		assertTrue(Db.deleteById("USER_TBL", id));
		assertNull(Db.findById("USER_TBL", id));
	}

	@Test
	public void update_insertViaSql() {
		int rows = Db.update("insert into USER_TBL(name, age) values(?, ?)", "Sql", 9);
		assertEquals(1, rows);

		Long count = Db.queryColumn("select count(*) from USER_TBL where name = ?", "Sql");
		assertEquals(Long.valueOf(1L), count);
	}

	@Test
	public void paginate_returnsPage() {
		for (int i = 0; i < 5; i++) {
			Db.save("USER_TBL", new Record().set("name", "P" + i).set("age", i));
		}

		Page<Record> page = Db.paginate(1, 2, "select *", "from USER_TBL order by age");
		assertEquals(1, page.getPageNumber());
		assertEquals(2, page.getPageSize());
		assertEquals(5, page.getTotalRow());
		assertEquals(3, page.getTotalPage());
		assertEquals(2, page.getList().size());
	}

	@Test
	public void tx_commit_persists() {
		boolean committed = Db.tx(() -> {
			Db.update("insert into USER_TBL(name, age) values(?, ?)", "TxOk", 1);
			return true;	// 返回 true 提交事务
		});
		assertTrue(committed);

		Long count = Db.queryColumn("select count(*) from USER_TBL where name = ?", "TxOk");
		assertEquals(Long.valueOf(1L), count);
	}

	@Test
	public void tx_rollback_doesNotPersist() {
		boolean committed = Db.tx(() -> {
			Db.update("insert into USER_TBL(name, age) values(?, ?)", "TxRollback", 1);
			return false;	// 返回 false 回滚事务
		});
		assertFalse(committed);

		Long count = Db.queryColumn("select count(*) from USER_TBL where name = ?", "TxRollback");
		assertEquals(Long.valueOf(0L), count);
	}
}
