/**
 * Copyright (c) 2011-2023, James Zhan 詹波 (jfinal@126.com).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.jfinal.demo;

import java.sql.Connection;
import java.sql.DriverManager;

import com.jfinal.core.Controller;
import com.jfinal.kit.Kv;

/**
 * 示例控制器。
 * <ul>
 *   <li>GET /        当前环境与配置概要（JSON）</li>
 *   <li>GET /health  健康检查，返回 ok（供容器/编排健康探针使用）</li>
 *   <li>GET /db      按需校验数据库连通性（不影响应用启动）</li>
 * </ul>
 */
public class IndexController extends Controller {

	public void index() {
		Kv info = Kv.by("application", "jfinal-demo")
				.set("env", AppConfig.env())
				.set("port", AppConfig.getInt("server.port", 8080))
				.set("datasource", Kv.by("url", AppConfig.getString("datasource.url", ""))
						.set("username", AppConfig.getString("datasource.username", "")))
				.set("redis", Kv.by("host", AppConfig.getString("redis.host", ""))
						.set("port", AppConfig.getInt("redis.port", 6379)))
				.set("status", "UP");
		renderJson(info);
	}

	public void health() {
		renderText("ok");
	}

	public void db() {
		String url = AppConfig.getString("datasource.url", "");
		String user = AppConfig.getString("datasource.username", "");
		String pass = AppConfig.getString("datasource.password", "");
		try (Connection conn = DriverManager.getConnection(url, user, pass)) {
			boolean ok = conn.isValid(3);
			renderJson(Kv.by("db", ok ? "connected" : "invalid").set("url", url));
		} catch (Exception e) {
			getResponse().setStatus(503);
			renderJson(Kv.by("db", "error").set("message", e.getMessage()).set("url", url));
		}
	}
}
