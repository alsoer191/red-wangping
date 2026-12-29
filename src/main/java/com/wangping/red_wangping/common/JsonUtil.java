package com.wangping.red_wangping.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Simple, null-tolerant JSON helpers. All methods are safe to call with
 * blank/null input.
 */
public class JsonUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonUtil() {
    }

    /** Parse a JSON array string into a List of raw Objects. Returns empty list when blank/null or unparseable. */
    public static List<?> toList(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return MAPPER.readValue(json, new TypeReference<List<?>>() {
            });
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /** Parse a JSON array string into a List of Strings. Returns empty list on any failure. */
    public static List<String> listOf(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return MAPPER.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /** Parse a JSON object string into a Map<String,Object>. Returns empty map on failure/blank. */
    public static Map<String, Object> objectOf(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return MAPPER.readValue(json, new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    /** Serialize any object to a JSON string. Returns null on failure. */
    public static String toJson(Object o) {
        if (o == null) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(o);
        } catch (Exception e) {
            return null;
        }
    }
}