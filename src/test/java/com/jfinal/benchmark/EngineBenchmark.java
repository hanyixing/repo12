package com.jfinal.benchmark;

import com.jfinal.kit.Kv;
import com.jfinal.template.Engine;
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

import java.util.concurrent.TimeUnit;

/**
 * JFinal Enjoy 模板引擎基准测试
 *
 * 测试场景：
 * 1. 简单字符串模板渲染 — #(key)
 * 2. 循环模板渲染 — #for(i : list)#(i)#end
 * 3. 条件模板渲染 — #if(flag)true#else(false)#end
 *
 * 运行方式：mvn -Pbenchmark test-compile exec:java
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class EngineBenchmark {

	private Engine engine;

	@Setup
	public void setup() {
		engine = Engine.use();
		engine.setToClassPathSourceFactory();
	}

	@Benchmark
	public String simpleTemplate() {
		return engine.getTemplateByString("#(key)")
				.renderToString(Kv.of("key", "value"));
	}

	@Benchmark
	public String loopTemplate() {
		return engine.getTemplateByString("#for(i : list)#(i) #end")
				.renderToString(Kv.of("list", new int[]{1, 2, 3, 4, 5}));
	}

	@Benchmark
	public String conditionTemplate() {
		return engine.getTemplateByString("#if(flag)yes#else(no)#end")
				.renderToString(Kv.of("flag", true));
	}

	@Benchmark
	public String nestedTemplate() {
		String template = "#for(item : items)#(item.name): #(item.value)\n#end";
		Kv item1 = Kv.of("name", "cpu").set("value", "80%");
		Kv item2 = Kv.of("name", "mem").set("value", "60%");
		return engine.getTemplateByString(template)
				.renderToString(Kv.of("items", new Kv[]{item1, item2}));
	}
}
