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

import com.jfinal.config.Constants;
import com.jfinal.config.Handlers;
import com.jfinal.config.Interceptors;
import com.jfinal.config.JFinalConfig;
import com.jfinal.config.Plugins;
import com.jfinal.config.Routes;
import com.jfinal.template.Engine;

/**
 * JFinal 配置。devMode 依据激活的 profile 自动开启（dev/test 开启，prod 关闭）。
 *
 * <p>说明：数据库插件不在启动时连接，以保证容器/编排环境下的可靠启动；
 * 数据库配置的连通性由 {@link IndexController#db()} 按需校验。
 */
public class DemoConfig extends JFinalConfig {

	@Override
	public void configConstant(Constants me) {
		String env = AppConfig.env();
		me.setDevMode("dev".equals(env) || "test".equals(env));
	}

	@Override
	public void configRoute(Routes me) {
		me.add("/", IndexController.class);
	}

	@Override
	public void configEngine(Engine me) {
	}

	@Override
	public void configPlugin(Plugins me) {
		// 数据源延迟连接（见 IndexController#db），避免启动期强依赖数据库
	}

	@Override
	public void configInterceptor(Interceptors me) {
	}

	@Override
	public void configHandler(Handlers me) {
	}
}
