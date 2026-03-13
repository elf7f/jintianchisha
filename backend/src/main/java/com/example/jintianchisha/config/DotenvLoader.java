package com.example.jintianchisha.config;

import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 读取项目根目录 .env 文件的工具类。
 *
 * <p>Spring Boot 自身不会默认读取 .env，所以这里手动解析，
 * 再把结果作为默认配置注入到应用上下文中。</p>
 */
public final class DotenvLoader {

    private static final List<Path> CANDIDATES = List.of(
            Path.of(".env"),
            Path.of("..", ".env")
    );

    private DotenvLoader() {
    }

    /**
     * 尝试从多个候选路径查找 .env，兼容在项目根目录或 backend 目录启动的场景。
     */
    public static Map<String, Object> loadDefaults() {
        for (Path candidate : CANDIDATES) {
            Path normalized = candidate.toAbsolutePath().normalize();
            if (!Files.isRegularFile(normalized)) {
                continue;
            }
            try {
                return parse(normalized);
            } catch (IOException ignored) {
                return Map.of();
            }
        }
        return Map.of();
    }

    /**
     * 逐行解析 .env 内容，仅处理最常见的 KEY=VALUE 形式。
     */
    private static Map<String, Object> parse(Path dotenvPath) throws IOException {
        Map<String, Object> values = new LinkedHashMap<>();
        for (String rawLine : Files.readAllLines(dotenvPath)) {
            String line = rawLine.trim();
            if (!StringUtils.hasText(line) || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("export ")) {
                line = line.substring(7).trim();
            }
            int separatorIndex = line.indexOf('=');
            if (separatorIndex <= 0) {
                continue;
            }
            String key = line.substring(0, separatorIndex).trim();
            String value = stripQuotes(line.substring(separatorIndex + 1).trim());
            if (!StringUtils.hasText(key)) {
                continue;
            }
            // 如果系统环境变量或 JVM 参数已经显式设置，则以它们为准，不覆盖。
            if (System.getenv().containsKey(key) || System.getProperty(key) != null) {
                continue;
            }
            values.put(key, value);
        }
        return values;
    }

    /**
     * 去掉单引号或双引号包裹，兼容常见的 .env 写法。
     */
    private static String stripQuotes(String value) {
        if (value.length() >= 2) {
            boolean doubleQuoted = value.startsWith("\"") && value.endsWith("\"");
            boolean singleQuoted = value.startsWith("'") && value.endsWith("'");
            if (doubleQuoted || singleQuoted) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}
