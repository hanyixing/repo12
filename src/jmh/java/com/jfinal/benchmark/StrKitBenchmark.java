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

package com.jfinal.benchmark;

import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import com.jfinal.kit.Kv;
import com.jfinal.kit.StrKit;
import com.jfinal.template.Engine;
import com.jfinal.template.Template;

/**
 * JMH 基准测试：覆盖框架中两个无第三方依赖的热点路径——
 *   1) {@link StrKit} 字符串工具方法；
 *   2) JFinal 内置模板引擎 {@link Engine} 的渲染。
 *
 * 仅在 jmh profile 激活时编译（源码根：src/jmh/java，见 pom.xml）。
 *
 * 运行：
 *   mvn -P jmh -s examples/demo/maven-settings.xml clean test-compile \
 *       org.codehaus.mojo:exec-maven-plugin:java
 * 快速运行（更短迭代）：
 *   mvn -P jmh test-compile exec:java -Dexec.args="-f 1 -wi 1 -i 2 -w 1s -r 1s"
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
@State(Scope.Thread)
public class StrKitBenchmark {

	private String blankText;
	private String normalText;
	private String camelText;

	private Engine engine;
	private Template template;
	private Kv data;

	@Setup
	public void setup() {
		blankText = "   \t  \n  ";
		normalText = "jFinalFrameworkBenchmark";
		camelText = "UserAccountController";

		engine = Engine.use("jmh");
		engine.setToClassPathSourceFactory();
		template = engine.getTemplateByString("#(key)");
		data = Kv.of("key", "value");
	}

	@Benchmark
	public boolean strKit_isBlank_onBlank() {
		return StrKit.isBlank(blankText);
	}

	@Benchmark
	public boolean strKit_isBlank_onNormal() {
		return StrKit.isBlank(normalText);
	}

	@Benchmark
	public String strKit_firstCharToUpperCase() {
		return StrKit.firstCharToUpperCase(normalText);
	}

	@Benchmark
	public String strKit_firstCharToLowerCase() {
		return StrKit.firstCharToLowerCase(camelText);
	}

	@Benchmark
	public void template_renderToString(Blackhole bh) {
		bh.consume(template.renderToString(data));
	}
}
