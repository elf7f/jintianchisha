package com.example.jintianchisha.config;

import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DotenvLoader {

    private static final List<Path> CANDIDATES = List.of(
            Path.of(".env"),
            Path.of("..", ".env")
    );

    private DotenvLoader() {
    }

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
            if (System.getenv().containsKey(key) || System.getProperty(key) != null) {
                continue;
            }
            values.put(key, value);
        }
        return values;
    }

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
