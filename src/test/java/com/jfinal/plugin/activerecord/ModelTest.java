package com.jfinal.plugin.activerecord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * 针对 Model 的“纯数据”行为进行单元测试，不依赖数据库连接。
 *
 * 说明：未启动 ActiveRecordPlugin 时 {@code _getTable()} 返回 null，set(...) 不做列校验，
 * attrs / modifyFlag 容器取自 DbKit.brokenConfig，因此可在无数据库环境下覆盖
 * set/put/get/remove/keep/clear/toRecord/toMap/toJson/equals/hashCode 等方法。
 */
public class ModelTest {

	// 未映射到任何表的 Model 子类（无数据库连接场景）
	public static class Blog extends Model<Blog> {
		private static final long serialVersionUID = 1L;
	}

	@Test
	public void set_get_roundtrip() {
		Blog b = new Blog();
		b.set("title", "hello").set("count", 5);
		assertEquals("hello", b.get("title"));
		assertEquals(Integer.valueOf(5), b.get("count"));
		assertEquals(2, b.size());
	}

	@Test
	public void typedGetters_convertViaTypeKit() {
		Blog b = new Blog();
		b.set("n", "123").set("flag", "true");
		assertEquals(Integer.valueOf(123), b.getInt("n"));
		assertEquals(Long.valueOf(123L), b.getLong("n"));
		assertEquals("123", b.getStr("n"));
		assertTrue(b.getBoolean("flag"));
	}

	@Test
	public void set_addsModifyFlag_put_doesNot() {
		Blog b = new Blog();
		b.put("a", 1);
		assertFalse(b._getModifyFlag().contains("a"), "put 不应记录 modifyFlag");

		b.set("c", 3);
		assertTrue(b._getModifyFlag().contains("c"), "set 应记录 modifyFlag");
	}

	@Test
	public void remove_dropsAttrAndFlag() {
		Blog b = new Blog();
		b.set("a", 1).set("b", 2);
		b.remove("a");
		assertNull(b.get("a"));
		assertFalse(b._getModifyFlag().contains("a"));
		assertEquals(1, b.size());
	}

	@Test
	public void removeNullValueAttrs_dropsOnlyNulls() {
		Blog b = new Blog();
		b.set("keep", 1).set("dropMe", null);
		b.removeNullValueAttrs();
		assertEquals(1, b.size());
		assertNotNull(b.get("keep"));
		assertNull(b.get("dropMe"));
	}

	@Test
	public void keepSingle_retainsOnlyOne() {
		Blog b = new Blog();
		b.set("a", 1).set("b", 2);
		b.keep("a");
		assertEquals(1, b.size());
		assertEquals(Integer.valueOf(1), b.get("a"));
		assertNull(b.get("b"));
	}

	@Test
	public void keepVarargs_retainsSubset() {
		Blog b = new Blog();
		b.set("a", 1).set("b", 2).set("c", 3);
		b.keep("a", "c");
		assertEquals(2, b.size());
		assertNotNull(b.get("a"));
		assertNull(b.get("b"));
		assertNotNull(b.get("c"));
	}

	@Test
	public void clear_removesEverything() {
		Blog b = new Blog();
		b.set("a", 1).set("b", 2);
		b.clear();
		assertEquals(0, b.size());
	}

	@Test
	public void setAttrs_fromMap_andAttrNamesValues() {
		Map<String, Object> map = new HashMap<>();
		map.put("x", 1);
		map.put("y", 2);

		Blog b = new Blog();
		b._setAttrs(map);
		assertEquals(2, b.size());

		String[] names = b._getAttrNames();
		Object[] values = b._getAttrValues();
		assertEquals(2, names.length);
		assertEquals(2, values.length);
	}

	@Test
	public void toRecord_carriesAttrs() {
		Blog b = new Blog();
		b.set("k", "v");
		Record r = b.toRecord();
		assertEquals("v", r.get("k"));
	}

	@Test
	public void toMap_returnsAttrs() {
		Blog b = new Blog();
		b.set("k", "v");
		Map<String, Object> map = b.toMap();
		assertEquals("v", map.get("k"));
	}

	@Test
	public void toJson_containsKey() {
		Blog b = new Blog();
		b.set("name", "James");
		String json = b.toJson();
		assertNotNull(json);
		assertTrue(json.contains("name"), "json 应包含字段名");
	}

	@Test
	public void equals_and_hashCode_basedOnAttrs() {
		Blog a = new Blog();
		a.set("id", 1).set("name", "x");
		Blog b = new Blog();
		b.set("id", 1).set("name", "x");
		Blog c = new Blog();
		c.set("id", 2).set("name", "y");

		assertEquals(a, b);
		assertEquals(a.hashCode(), b.hashCode());
		assertNotEquals(a, c);
	}
}
