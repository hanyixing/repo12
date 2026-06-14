package com.jfinal.plugin.activerecord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jfinal.plugin.activerecord.dialect.H2Dialect;

/**
 * 针对 Model 的增删改查（CRUD）进行集成测试，使用 H2 内存数据库。
 *
 * 通过 addMapping("USER_M", "id", User.class) 建立 Model 与表的映射后，
 * 即可使用 save()/update()/delete()/findById()/findAll() 等需要真实连接的方法。
 */
public class ModelDbTest {

	private static ActiveRecordPlugin arp;

	// 映射到 USER_M 表的 Model 子类
	public static class User extends Model<User> {
		private static final long serialVersionUID = 1L;
	}

	private static final User dao = new User().dao();

	@BeforeAll
	public static void setUp() throws Exception {
		DbKit.removeConfig("main");	// 防御性清理

		JdbcDataSource ds = new JdbcDataSource();
		// DATABASE_TO_LOWER=TRUE 使列名为小写，确保 hasColumnLabel("name") 与读取的列名匹配
		ds.setURL("jdbc:h2:mem:modeldbtest;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
		ds.setUser("sa");
		ds.setPassword("");

		// Model 映射在 arp.start() 时会反射读取表结构，故表必须先于 start() 存在。
		// 此时 Db.MAIN 尚未初始化，使用原始连接建表。
		try (Connection c = ds.getConnection(); Statement st = c.createStatement()) {
			st.execute("create table USER_M (id bigint auto_increment primary key, name varchar(50), age int)");
		}

		arp = new ActiveRecordPlugin("main", ds)
				.setDialect(new H2Dialect())
				.addMapping("USER_M", "id", User.class);
		arp.start();
	}

	@AfterAll
	public static void tearDown() {
		if (arp != null) {
			arp.stop();
		}
	}

	@BeforeEach
	public void clean() {
		Db.update("delete from USER_M");
	}

	@Test
	public void save_generatesId() {
		User u = new User().set("name", "Alice").set("age", 18);
		assertTrue(u.save(), "save 应成功");
		assertNotNull(u.getLong("id"), "save 后应回填自增主键");
	}

	@Test
	public void findById_loadsRow() {
		User u = new User().set("name", "Bob").set("age", 22);
		u.save();
		Long id = u.getLong("id");

		User loaded = dao.findById(id);
		assertNotNull(loaded);
		assertEquals("Bob", loaded.getStr("name"));
		assertEquals(Integer.valueOf(22), loaded.getInt("age"));
	}

	@Test
	public void update_changesRow() {
		User u = new User().set("name", "Carol").set("age", 30);
		u.save();
		Long id = u.getLong("id");

		u.set("name", "Caroline");
		assertTrue(u.update(), "update 应成功");

		User loaded = dao.findById(id);
		assertEquals("Caroline", loaded.getStr("name"));
	}

	@Test
	public void delete_removesRow() {
		User u = new User().set("name", "Dave").set("age", 40);
		u.save();
		Long id = u.getLong("id");

		assertTrue(u.delete(), "delete 应成功");
		assertNull(dao.findById(id));
	}

	@Test
	public void findAll_returnsAllRows() {
		new User().set("name", "E1").set("age", 1).save();
		new User().set("name", "E2").set("age", 2).save();

		List<User> all = dao.findAll();
		assertEquals(2, all.size());
	}

	@Test
	public void set_unknownColumn_throws() {
		User u = new User();
		// 表已映射，设置不存在的列应抛出 ActiveRecordException
		assertThrows(ActiveRecordException.class, () -> u.set("not_a_column", "x"));
	}
}
