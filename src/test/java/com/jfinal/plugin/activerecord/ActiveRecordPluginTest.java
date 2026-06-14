package com.jfinal.plugin.activerecord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;

import javax.sql.DataSource;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jfinal.plugin.activerecord.dialect.H2Dialect;

/**
 * 针对 ActiveRecordPlugin 的构造校验、配置项与启动/停止生命周期进行单元测试。
 *
 * - 构造与 setter 的参数校验使用普通断言（assertThrows）。
 * - 自动方言识别（autoConfigDialect）使用 Mockito 模拟 IDataSourceProvider。
 * - 涉及 start()/stop() 的用例会注册名为 "main" 的全局配置，
 *   通过 @AfterEach 调用 DbKit.removeConfig("main") 保证用例间互不污染。
 */
@ExtendWith(MockitoExtension.class)
public class ActiveRecordPluginTest {

	@Mock
	IDataSourceProvider provider;

	private static DataSource h2DataSource(String url) {
		JdbcDataSource ds = new JdbcDataSource();
		ds.setURL(url);
		ds.setUser("sa");
		ds.setPassword("");
		return ds;
	}

	@AfterEach
	public void cleanup() {
		// 防御性清理，避免某个用例失败后污染全局静态配置
		DbKit.removeConfig("main");
	}

	// ---------- 构造方法参数校验 ----------

	@Test
	public void ctor_blankConfigNameThrows() {
		DataSource ds = h2DataSource("jdbc:h2:mem:arp_ctor1");
		assertThrows(IllegalArgumentException.class, () -> new ActiveRecordPlugin("", ds));
	}

	@Test
	public void ctor_nullDataSourceThrows() {
		assertThrows(IllegalArgumentException.class, () -> new ActiveRecordPlugin("main", (DataSource) null));
	}

	@Test
	public void ctor_nullProviderThrows() {
		assertThrows(IllegalArgumentException.class, () -> new ActiveRecordPlugin("main", (IDataSourceProvider) null));
	}

	@Test
	public void ctor_nullConfigThrows() {
		assertThrows(IllegalArgumentException.class, () -> new ActiveRecordPlugin((Config) null));
	}

	// ---------- setter 参数校验 ----------

	@Test
	public void setters_nullArgsThrow() {
		ActiveRecordPlugin arp = new ActiveRecordPlugin("main", h2DataSource("jdbc:h2:mem:arp_set"));
		assertThrows(IllegalArgumentException.class, () -> arp.setCache(null));
		assertThrows(IllegalArgumentException.class, () -> arp.setDialect(null));
		assertThrows(IllegalArgumentException.class, () -> arp.setContainerFactory(null));
		assertThrows(IllegalArgumentException.class, () -> arp.setDbProFactory(null));
	}

	// ---------- 配置项与 getter ----------

	@Test
	public void config_namingAndFluentSetters() {
		ActiveRecordPlugin arp = new ActiveRecordPlugin("main", h2DataSource("jdbc:h2:mem:arp_cfg"));
		assertEquals("main", arp.getConfig().getName());

		// 链式调用应返回自身
		assertSame(arp, arp.setShowSql(true));
		assertSame(arp, arp.addMapping("t", ModelTest.Blog.class));
		assertSame(arp, arp.setTransactionLevel(Connection.TRANSACTION_READ_COMMITTED));

		arp.setDevMode(true);
		assertEquals(Boolean.TRUE, arp.getDevMode());

		assertNotNull(arp.getSqlKit(), "getSqlKit 不应为 null");
		assertNotNull(arp.getEngine(), "getEngine 不应为 null");
	}

	@Test
	public void setDialect_appliesDialect() {
		ActiveRecordPlugin arp = new ActiveRecordPlugin("main", h2DataSource("jdbc:h2:mem:arp_dialect"));
		arp.setDialect(new H2Dialect());
		assertTrue(arp.getConfig().getDialect() instanceof H2Dialect);
	}

	// ---------- Mockito：自动方言识别 ----------

	@Test
	public void start_autoConfigDialect_usesProviderAndDetectsH2() {
		DataSource h2Ds = h2DataSource("jdbc:h2:mem:arp_autocfg;DB_CLOSE_DELAY=-1");
		when(provider.getDataSource()).thenReturn(h2Ds);
		when(provider.getJdbcUrl()).thenReturn("jdbc:h2:mem:arp_autocfg");

		ActiveRecordPlugin arp = new ActiveRecordPlugin("main", provider);
		arp.setAutoConfigDialect(true);
		assertTrue(arp.start());

		assertTrue(arp.getConfig().getDialect() instanceof H2Dialect, "应根据 jdbcUrl 自动识别为 H2Dialect");
		verify(provider).getDataSource();

		assertTrue(arp.stop());
	}

	// ---------- 启动/停止生命周期 ----------

	@Test
	public void startRegistersConfig_isIdempotent_stopRemoves() {
		ActiveRecordPlugin arp = new ActiveRecordPlugin("main", h2DataSource("jdbc:h2:mem:arp_lifecycle;DB_CLOSE_DELAY=-1"))
				.setDialect(new H2Dialect());

		assertNull(DbKit.getConfig("main"), "启动前不应存在 main 配置");
		assertTrue(arp.start());
		assertNotNull(DbKit.getConfig("main"), "启动后应注册 main 配置");

		// 再次 start 应幂等返回 true，且不抛出“配置已存在”异常
		assertTrue(arp.start());

		assertTrue(arp.stop());
		assertNull(DbKit.getConfig("main"), "停止后应移除 main 配置");
	}

	@Test
	public void start_withoutDataSourceOrProviderThrows() {
		// Config 的 dataSource 为 null 且未提供 provider，start() 应抛运行期异常
		ActiveRecordPlugin arp = new ActiveRecordPlugin(new Config("main", null, DbKit.DEFAULT_TRANSACTION_LEVEL));
		assertThrows(RuntimeException.class, arp::start);
	}

	@Test
	public void getDevMode_defaultsToNull() {
		ActiveRecordPlugin arp = new ActiveRecordPlugin("main", h2DataSource("jdbc:h2:mem:arp_devmode"));
		assertNull(arp.getDevMode(), "未显式设置时 devMode 默认为 null");
	}
}
