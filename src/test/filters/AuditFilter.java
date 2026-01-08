package com.jodo.user.security.filters;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.ByteArrayOutputStream;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@Slf4j
public class AuditFilter extends OncePerRequestFilter {

    private static final String REQUEST_ID = "Request-Id";
    private static final String CORRELATION_ID = "Correlation-Id";

    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return true;
    }

    public AuditFilter() {
        System.out.println(">>> AuditFilter CREATED");
    }

    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return true;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        long startTime = System.currentTimeMillis();
        ContentCachingRequestWrapper cachedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper cachedResponse = new ContentCachingResponseWrapper(response);
        String requestId = getOrCreate(request, REQUEST_ID);
        String correlationId = getOrCreate(request, CORRELATION_ID);
        MDC.put("requestId", requestId);
        MDC.put("correlationId", correlationId);

        response.setHeader(REQUEST_ID, requestId);
        response.setHeader(CORRELATION_ID, correlationId);
        try {
            filterChain.doFilter(cachedRequest, cachedResponse);
        } finally {
            logAudit(cachedRequest, cachedResponse, requestId, correlationId, startTime);
            cachedResponse.copyBodyToResponse();
            MDC.clear();
        }
    }

    private String getOrCreate(HttpServletRequest request, String header) {
        Object existing = request.getAttribute(header);
        if (existing != null) {
            return existing.toString();
        }

        String value = request.getHeader(header);
        if (header.equals(REQUEST_ID)) {
            if (value == null || value.isBlank()) {
                value = getRequestId(request, header);
            }
        } else {
            value = getCorrelationId(request, header);
        }

        request.setAttribute(header, value);
        return value;
    }

    private String getCorrelationId(HttpServletRequest request, String headerName) {
        String value = request.getHeader(headerName);
        return (value == null || value.isBlank()) ? "CID-" + System.currentTimeMillis() : value;
    }

    private String getRequestId(HttpServletRequest request, String headerName) {
        String value = request.getHeader(headerName);
        return (value == null || value.isBlank()) ? "RID-" + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now()) : value;
    }

    private void logAudit(ContentCachingRequestWrapper req,
                          ContentCachingResponseWrapper res,
                          String requestId,
                          String correlationId, long startTime) {

        ObjectMapper mapper = new ObjectMapper();
        String fullUrl = req.getRequestURL().toString();
        if (req.getQueryString() != null) {
            fullUrl += "?" + req.getQueryString();
        }
        Map<String, Object> audit = new LinkedHashMap<>();
        audit.put("success", res.getStatus() < 400);
        audit.put("requestId", requestId);
        audit.put("correlationId", correlationId);
        audit.put("timestamp", LocalDateTime.now().toString());
        audit.put("method", req.getMethod());
        audit.put("uri", fullUrl);
        audit.put("query", req.getQueryString());
        audit.put("status", res.getStatus());
        audit.put("durationMs", System.currentTimeMillis() - startTime);
        audit.put("clientIp", getClientIp(req));
        audit.put("reqHeaders", getRequestHeaders(req));
        audit.put("resHeaders", getResponseHeaders(res));
        audit.put("requestBody", getBody(req.getContentAsByteArray()));
        audit.put("responseBody", getBody(res.getContentAsByteArray()));
        audit.put("processingTime", (System.currentTimeMillis() - startTime));
        try {
            log.info("API_AUDIT {}", mapper.writeValueAsString(audit));
        } catch (Exception e) {
            log.error("Failed to log audit event", e);
        }
    }

    private String getOrCreateId(HttpServletRequest request, String header) {
        String id = request.getHeader(header);
        if (id == null || id.isBlank()) {
            id = "RID-" + System.currentTimeMillis();
        }
        return id;
    }

    private String getBody(byte[] content) {
        if (content == null || content.length == 0) return "";
        return new String(content, StandardCharsets.UTF_8);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        }
        return ip.equals("0:0:0:0:0:0:0:1") ? "127.0.0.1" : ip;
    }

    private String getRequestHeaders(ContentCachingRequestWrapper request) {
        StringBuilder headers = new StringBuilder();

        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            headers.append(headerName)
                    .append("=")
                    .append(request.getHeader(headerName))
                    .append("; ");
        }

        return headers.toString();
    }

    private String getResponseHeaders(ContentCachingResponseWrapper response) {
        StringBuilder headers = new StringBuilder();

        for (String headerName : response.getHeaderNames()) {
            headers.append(headerName)
                    .append("=")
                    .append(response.getHeader(headerName))
                    .append("; ");
        }

        return headers.toString();
    }

    class CachedBodyHttpServletRequest extends HttpServletRequestWrapper {
        private final byte[] cachedBody;

        public CachedBodyHttpServletRequest(HttpServletRequest request) throws IOException {
            super(request);
            InputStream requestInputStream = request.getInputStream();
            this.cachedBody = requestInputStream.readAllBytes();
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(this.cachedBody);
            return new DelegatingServletInputStream(byteArrayInputStream);
        }

        class DelegatingServletInputStream extends ServletInputStream {

            private final InputStream sourceStream;

            public DelegatingServletInputStream(InputStream sourceStream) {
                this.sourceStream = sourceStream;
            }

            @Override
            public int read() throws IOException {
                return this.sourceStream.read();
            }

            @Override
            public boolean isFinished() {
                try {
                    return sourceStream.available() == 0;
                } catch (IOException e) {
                    return true;
                }
            }

            @Override
            public boolean isReady() {
                return true; // Always ready for reading
            }

            @Override
            public void setReadListener(ReadListener readListener) {
                // Not implemented
                throw new UnsupportedOperationException("Not implemented");
            }
        }

    }

    class CachedBodyHttpServletResponse extends HttpServletResponseWrapper {

        private final ByteArrayOutputStream cachedContent = new ByteArrayOutputStream();
        private final ServletOutputStream outputStream;

        public CachedBodyHttpServletResponse(HttpServletResponse response) {
            super(response);
            this.outputStream = new ServletOutputStream() {
                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setWriteListener(WriteListener listener) {
                }

                @Override
                public void write(int b) throws IOException {
                    cachedContent.write(b);
                    response.getOutputStream().write(b);
                }
            };
        }

        @Override
        public ServletOutputStream getOutputStream() {
            return outputStream;
        }
    }
}
