package com.jfinal.demo;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 应用配置加载器
 *
 * 加载 classpath 下的 application.yml 作为基础配置，
 * 再叠加 application-{env}.yml 的环境覆盖配置。
 * 环境通过环境变量 APP_ENV 或系统属性 app.env 指定，缺省 dev。
 * 支持 ${VAR} 和 ${VAR:default} 占位符，优先读取环境变量，其次系统属性，最后使用默认值。
 */
public class AppConfig {

	private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^:}]+)(?::([^}]*))?\\}");
	private static final String ENV;
	private static final Map<String, Object> CONFIG;

	private AppConfig() {
	}

	public static String env() {
		return ENV;
	}

	public static String getString(String key, String defaultValue) {
		Object value = raw(key);
		return value != null ? resolve(value.toString()) : defaultValue;
	}

	public static int getInt(String key, int defaultValue) {
		Object value = raw(key);
		if (value == null) {
			return defaultValue;
		}
		String resolved = resolve(value.toString());
		try {
			return Integer.parseInt(resolved);
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	public static boolean getBoolean(String key, boolean defaultValue) {
		Object value = raw(key);
		if (value == null) {
			return defaultValue;
		}
		String resolved = resolve(value.toString());
		return Boolean.parseBoolean(resolved);
	}

	@SuppressWarnings("unchecked")
	private static Object raw(String key) {
		Map<String, Object> current = CONFIG;
		String[] parts = key.split("\\.");
		for (int i = 0; i < parts.length - 1; i++) {
			Object next = current.get(parts[i]);
			if (next instanceof Map) {
				current = (Map<String, Object>) next;
			} else {
				return null;
			}
		}
		return current.get(parts[parts.length - 1]);
	}

	private static String resolve(String value) {
		Matcher matcher = PLACEHOLDER.matcher(value);
		StringBuffer sb = new StringBuffer();
		while (matcher.find()) {
			String varName = matcher.group(1);
			String fallback = matcher.group(2);
			String resolved = System.getenv(varName);
			if (resolved == null || resolved.isEmpty()) {
				resolved = System.getProperty(varName);
			}
			if ((resolved == null || resolved.isEmpty()) && fallback != null) {
				resolved = fallback;
			}
			matcher.appendReplacement(sb, resolved != null ? Matcher.quoteReplacement(resolved) : "");
		}
		matcher.appendTail(sb);
		return sb.toString();
	}

	@SuppressWarnings("unchecked")
	private static void deepMerge(Map<String, Object> base, Map<String, Object> overlay) {
		for (Map.Entry<String, Object> entry : overlay.entrySet()) {
			String key = entry.getKey();
			Object overlayValue = entry.getValue();
			Object baseValue = base.get(key);
			if (baseValue instanceof Map && overlayValue instanceof Map) {
				deepMerge((Map<String, Object>) baseValue, (Map<String, Object>) overlayValue);
			} else {
				base.put(key, overlayValue);
			}
		}
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> load(String resource) {
		try (InputStream is = AppConfig.class.getClassLoader().getResourceAsStream(resource)) {
			if (is == null) {
				return new LinkedHashMap<>();
			}
			Map<String, Object> map = new Yaml().loadAs(is, Map.class);
			return map != null ? map : new LinkedHashMap<>();
		} catch (Exception e) {
			System.err.println("Failed to load config: " + resource);
			e.printStackTrace();
			return new LinkedHashMap<>();
		}
	}

	static {
		String env = System.getenv("APP_ENV");
		if (env == null || env.trim().isEmpty()) {
			env = System.getProperty("app.env");
		}
		ENV = (env == null || env.trim().isEmpty()) ? "dev" : env.trim();

		Map<String, Object> merged = new LinkedHashMap<>();
		deepMerge(merged, load("application.yml"));
		deepMerge(merged, load("application-" + ENV + ".yml"));
		CONFIG = merged;
	}
}
