package com.example.leaningassistent.action;

import java.io.IOException;
import java.util.Map;
import java.util.function.Supplier;

import org.apache.struts2.ActionSupport;
import org.apache.struts2.action.ServletRequestAware;
import org.apache.struts2.action.ServletResponseAware;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.leaningassistent.web.ApiException;
import com.example.leaningassistent.web.Payload;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Struts Action 的统一边界：读取 JSON、包裹响应、把异常变成结构化错误。
 */
public abstract class BaseApiAction extends ActionSupport
        implements ServletRequestAware, ServletResponseAware {

    private static final Logger log = LoggerFactory.getLogger(BaseApiAction.class);
    private static final int MAX_BODY_BYTES = 1_000_000;

    protected final ObjectMapper json;
    protected HttpServletRequest request;
    protected HttpServletResponse response;
    protected Map<String, Object> payload = Payload.error("INTERNAL_ERROR", "请求处理失败，请稍后重试。");

    protected BaseApiAction(ObjectMapper json) {
        this.json = json;
    }

    @Override
    public void withServletRequest(HttpServletRequest request) {
        this.request = request;
    }

    @Override
    public void withServletResponse(HttpServletResponse response) {
        this.response = response;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    protected String run(Supplier<?> handler) {
        try {
            payload = Payload.ok(handler.get());
        } catch (ApiException ex) {
            response.setStatus(ex.status());
            payload = Payload.error(ex.code(), ex.getMessage());
        } catch (Exception ex) {
            log.error("Struts Action 执行失败", ex);
            if (response != null) {
                response.setStatus(500);
            }
            payload = Payload.error("INTERNAL_ERROR", "服务开小差了，请稍后再试。");
        }
        return "success";
    }

    protected <T> T body(Class<T> type) {
        if (request == null) {
            throw ApiException.badRequest("请求上下文不可用。");
        }
        try {
            byte[] raw = request.getInputStream().readAllBytes();
            if (raw.length == 0) {
                throw ApiException.badRequest("请求内容为空。");
            }
            if (raw.length > MAX_BODY_BYTES) {
                throw ApiException.badRequest("请求内容过大。");
            }
            return json.readValue(raw, type);
        } catch (JacksonException ex) {
            throw ApiException.badRequest("请求 JSON 格式不正确。");
        } catch (IOException ex) {
            throw ApiException.badRequest("无法读取请求内容。");
        }
    }

    protected String query(String name, String fallback) {
        if (request == null) {
            return fallback;
        }
        String value = request.getParameter(name);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    protected int intQuery(String name, int fallback) {
        try {
            return Integer.parseInt(query(name, String.valueOf(fallback)));
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
