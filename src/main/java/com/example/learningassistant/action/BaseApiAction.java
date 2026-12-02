package com.example.learningassistant.action;

import java.io.IOException;
import java.util.Map;
import java.util.function.Supplier;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts2.interceptor.ServletRequestAware;
import org.apache.struts2.interceptor.ServletResponseAware;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StreamUtils;

import com.example.learningassistant.web.ApiException;
import com.example.learningassistant.web.Payload;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opensymphony.xwork2.ActionSupport;

/**
 * Struts Action 的统一边界：读取 JSON、包裹响应、把异常变成结构化错误。
 *
 * <p>Action 直接把 JSON 写入响应，不使用 Struts 的 json 结果类型，
 * 这样 HTTP 状态码、UTF-8 和错误结构都由本类完全控制。</p>
 */
public abstract class BaseApiAction extends ActionSupport
        implements ServletRequestAware, ServletResponseAware {

    private static final Logger log = LoggerFactory.getLogger(BaseApiAction.class);
    private static final int MAX_BODY_BYTES = 1000000;

    protected final ObjectMapper json;
    protected HttpServletRequest request;
    protected HttpServletResponse response;
    protected Map<String, Object> payload = Payload.error("INTERNAL_ERROR", "请求处理失败，请稍后重试。");

    protected BaseApiAction(ObjectMapper json) {
        this.json = json;
    }

    @Override
    public void setServletRequest(HttpServletRequest request) {
        this.request = request;
    }

    @Override
    public void setServletResponse(HttpServletResponse response) {
        this.response = response;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    protected String run(Supplier<?> handler) {
        try {
            payload = Payload.ok(handler.get());
        } catch (ApiException ex) {
            if (response != null) {
                response.setStatus(ex.getStatus());
            }
            payload = Payload.error(ex.getCode(), ex.getMessage());
        } catch (Exception ex) {
            log.error("Struts Action 执行失败", ex);
            if (response != null) {
                response.setStatus(500);
            }
            payload = Payload.error("INTERNAL_ERROR", "服务开小差了，请稍后再试。");
        }
        writeJson();
        return null;
    }

    protected <T> T body(Class<T> type) {
        if (request == null) {
            throw ApiException.badRequest("请求上下文不可用。");
        }
        try {
            byte[] raw = StreamUtils.copyToByteArray(request.getInputStream());
            if (raw.length == 0) {
                throw ApiException.badRequest("请求内容为空。");
            }
            if (raw.length > MAX_BODY_BYTES) {
                throw ApiException.badRequest("请求内容过大。");
            }
            return json.readValue(raw, type);
        } catch (JsonProcessingException ex) {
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
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    protected int intQuery(String name, int fallback) {
        try {
            return Integer.parseInt(query(name, String.valueOf(fallback)));
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private void writeJson() {
        if (response == null) {
            log.error("ServletResponse 不可用，无法输出 JSON");
            return;
        }
        try {
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(json.writeValueAsString(payload));
            response.getWriter().flush();
        } catch (IOException ex) {
            log.error("输出 JSON 失败", ex);
        }
    }
}
