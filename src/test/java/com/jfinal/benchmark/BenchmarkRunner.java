package com.jfinal.benchmark;

import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

/**
 * JMH 基准测试运行入口
 *
 * 运行方式：
 *   mvn -Pbenchmark test-compile exec:java
 *
 * 或直接运行：
 *   java -cp target/test-classes:target/classes:... com.jfinal.benchmark.BenchmarkRunner
 */
public class BenchmarkRunner {

	public static void main(String[] args) throws RunnerException {
		Options opt = new OptionsBuilder()
				.include(EngineBenchmark.class.getSimpleName())
				.build();
		new Runner(opt).run();
	}
}
