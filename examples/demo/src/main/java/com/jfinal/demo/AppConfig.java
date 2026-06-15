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

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.yaml.snakeyaml.Yaml;

/**
 * 环境配置加载器：实现 dev/test/prod 配置分离。
 *
 * <p>激活的 profile 由环境变量 {@code APP_ENV}（或系统属性 {@code app.env}）决定，
 * 缺省为 {@code dev}。先加载基础配置 {@code application.yml}，再用
 * {@code application-{env}.yml} 覆盖，从而实现“基础 + 环境差异”的分层配置。
 *
 * <p>支持 {@code ${VAR}} 与 {@code ${VAR:default}} 形式的占位符，按
 * 环境变量 -> 系统属性 -> 默认值 的顺序解析，使生产配置无需硬编码敏感信息。
 */
public class AppConfig {

	private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^:}]+)(?::([^}]*))?\\}");

	private static final String ENV;
	private static final Map<String, Object> CONFIG;

	static {
		String e = System.getenv("APP_ENV");
		if (e == null || e.trim().isEmpty()) {
			e = System.getProperty("app.env");
		}
		ENV = (e == null || e.trim().isEmpty()) ? "dev" : e.trim();

		Map<String, Object> merged = new LinkedHashMap<>();
		deepMerge(merged, load("application.yml"));
		deepMerge(merged, load("application-" + ENV + ".yml"));
		CONFIG = merged;
	}

	private AppConfig() {}

	/** 当前激活的环境名（dev/test/prod）。 */
	public static String env() {
		return ENV;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> load(String resource) {
		try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream(resource)) {
			if (in == null) {
				return new LinkedHashMap<>();
			}
			Object data = new Yaml().load(in);
			return (data instanceof Map) ? (Map<String, Object>) data : new LinkedHashMap<>();
		} catch (Exception ex) {
			throw new RuntimeException("Failed to load config: " + resource, ex);
		}
	}

	@SuppressWarnings("unchecked")
	private static void deepMerge(Map<String, Object> base, Map<String, Object> overlay) {
		for (Map.Entry<String, Object> entry : overlay.entrySet()) {
			Object baseValue = base.get(entry.getKey());
			Object overlayValue = entry.getValue();
			if (baseValue instanceof Map && overlayValue instanceof Map) {
				deepMerge((Map<String, Object>) baseValue, (Map<String, Object>) overlayValue);
			} else {
				base.put(entry.getKey(), overlayValue);
			}
		}
	}

	@SuppressWarnings("unchecked")
	private static Object raw(String dottedKey) {
		Object node = CONFIG;
		for (String part : dottedKey.split("\\.")) {
			if (!(node instanceof Map)) {
				return null;
			}
			node = ((Map<String, Object>) node).get(part);
			if (node == null) {
				return null;
			}
		}
		return node;
	}

	public static String getString(String key, String def) {
		Object v = raw(key);
		return (v == null) ? def : resolve(String.valueOf(v));
	}

	public static int getInt(String key, int def) {
		String v = getString(key, null);
		if (v == null) {
			return def;
		}
		try {
			return Integer.parseInt(v.trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	public static boolean getBoolean(String key, boolean def) {
		String v = getString(key, null);
		return (v == null) ? def : Boolean.parseBoolean(v.trim());
	}

	private static String resolve(String value) {
		Matcher m = PLACEHOLDER.matcher(value);
		StringBuffer sb = new StringBuffer();
		while (m.find()) {
			String name = m.group(1).trim();
			String dft = (m.group(2) == null) ? "" : m.group(2);
			String resolved = System.getenv(name);
			if (resolved == null) {
				resolved = System.getProperty(name);
			}
			if (resolved == null) {
				resolved = dft;
			}
			m.appendReplacement(sb, Matcher.quoteReplacement(resolved));
		}
		m.appendTail(sb);
		return sb.toString();
	}
}
