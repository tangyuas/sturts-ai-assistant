package com.example.learningassistant.web;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一响应信封：{@code {"ok": true, "data": ...}} 或 {@code {"ok": false, "error": ...}}。
 */
public final class Payload {

    private Payload() {
    }

    public static Map<String, Object> ok(Object data) {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("ok", Boolean.TRUE);
        body.put("data", data);
        return body;
    }

    public static Map<String, Object> error(String code, String message) {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("ok", Boolean.FALSE);
        body.put("code", code);
        body.put("error", message);
        return body;
    }

    /**
     * 便捷构造有序 Map。参数按 key, value 成对传入，允许 null 值。
     */
    public static Map<String, Object> map(Object... pairs) {
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("map() 需要成对的 key/value");
        }
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return map;
    }
}
