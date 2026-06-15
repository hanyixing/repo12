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

import com.jfinal.server.undertow.UndertowServer;

/**
 * 应用入口。以 jfinal-undertow 启动。
 *
 * <p>绑定的 host/port 取自 classpath 下的 {@code undertow.txt}
 * （host = 0.0.0.0 以便容器外访问，port = 8080）；容器场景下通过端口映射对外暴露。
 * 数据库/Redis/日志等环境差异由 application-{env}.yml 提供（见 {@link AppConfig}）。
 */
public class DemoApplication {

	public static void main(String[] args) {
		System.out.println("Starting jfinal-demo [env=" + AppConfig.env() + ", host/port from undertow.txt]");
		UndertowServer.start(DemoConfig.class);
	}
}
