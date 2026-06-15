package com.jfinal.demo;

import com.jfinal.core.Controller;
import com.jfinal.kit.Kv;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * 首页控制器
 *
 * index()  — 返回应用基本信息 JSON
 * health() — 健康检查端点
 * db()     — 数据库连接检测
 */
public class IndexController extends Controller {

	public void index() {
		Kv data = Kv.by("application", "jfinal-demo")
				.set("env", AppConfig.env())
				.set("port", AppConfig.getInt("server.port", 8080))
				.set("datasource",
						Kv.by("url", AppConfig.getString("datasource.url", ""))
								.set("username", AppConfig.getString("datasource.username", "")))
				.set("redis",
						Kv.by("host", AppConfig.getString("redis.host", ""))
								.set("port", AppConfig.getInt("redis.port", 6379)))
				.set("status", "UP");
		renderJson(data);
	}

	public void health() {
		renderText("ok");
	}

	public void db() {
		String url = AppConfig.getString("datasource.url", "");
		String user = AppConfig.getString("datasource.username", "");
		String pass = AppConfig.getString("datasource.password", "");
		try (Connection conn = DriverManager.getConnection(url, user, pass)) {
			boolean valid = conn.isValid(3);
			renderJson(Kv.by("db", valid ? "connected" : "invalid")
					.set("url", url));
		} catch (Exception e) {
			getResponse().setStatus(503);
			renderJson(Kv.by("db", "error")
					.set("message", e.getMessage())
					.set("url", url));
		}
	}
}
