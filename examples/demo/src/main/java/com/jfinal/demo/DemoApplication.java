package com.jfinal.demo;

import com.jfinal.server.undertow.UndertowServer;

/**
 * jfinal-demo 启动入口
 *
 * 通过 UndertowServer 启动内嵌 Undertow 服务器，
 * undertow.txt 中配置了绑定的 host/port。
 */
public class DemoApplication {

	public static void main(String[] args) {
		System.out.println("Starting jfinal-demo [env=" + AppConfig.env() + "]");
		UndertowServer.start(DemoConfig.class);
	}
}
