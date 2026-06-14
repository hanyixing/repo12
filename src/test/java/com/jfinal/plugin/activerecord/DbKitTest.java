package com.jfinal.plugin.activerecord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 针对 DbKit 中不依赖数据库连接的工具方法进行单元测试。
 */
public class DbKitTest {

	// 用于 getUsefulClass 测试的普通 Model 子类（无 CGLIB / javassist 增强后缀）
	public static class Foo extends Model<Foo> {
		private static final long serialVersionUID = 1L;
	}

	@Test
	public void buildInSqlPara_buildsPlaceholdersAndFillsParas() {
		List<Object> paras = new ArrayList<>();
		StringBuilder sb = new StringBuilder();
		DbKit.buildInSqlPara(paras, sb, new Object[]{1, 2, 3});

		assertEquals("(?,?,?)", sb.toString());
		assertEquals(3, paras.size());
		assertEquals(1, paras.get(0));
		assertEquals(3, paras.get(2));
	}

	@Test
	public void getUsefulClass_returnsSameForPlainClass() {
		assertSame(Foo.class, DbKit.getUsefulClass(Foo.class));
	}

	@Test
	public void addConfig_nullThrows() {
		assertThrows(IllegalArgumentException.class, () -> DbKit.addConfig(null));
	}
}
