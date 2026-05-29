package com.one.hospitalplusbackend.config;

import com.one.hospitalplusbackend.security.JwtService;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MdcLoggingFilter implements Filter {

    private static final Logger apiLogger = LoggerFactory.getLogger("API_LOGGER");

    private final JwtService jwtService;

    @Override
    public void doFilter(
            ServletRequest servletRequest,
            ServletResponse servletResponse,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;

        try {
            setCommonMdc(request);
            setAuthMdc(request);

            apiLogger.info(
                    "REQUEST_START | method={} | uri={} | ip={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    request.getRemoteAddr()
            );

            chain.doFilter(servletRequest, servletResponse);

            apiLogger.info(
                    "REQUEST_END | method={} | uri={}",
                    request.getMethod(),
                    request.getRequestURI()
            );

        } finally {
            MDC.clear();
        }
    }

    private void setCommonMdc(HttpServletRequest request) {
        MDC.put("REQUEST_ID", UUID.randomUUID().toString());
        MDC.put("IP_ADDRESS", request.getRemoteAddr());
        MDC.put("API_PATH", request.getRequestURI());
    }

    private void setAuthMdc(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }

        String token = authHeader.substring(7);

        try {
            String id = jwtService.extractId(token);
            String role = jwtService.extractRole(token);

            MDC.put("AUTH_ID", id);
            MDC.put("ROLE_CODE", role);

            if ("MASTER_ADMIN".equals(role)) {
                MDC.put("MASTER_ADMIN_ID", id);
            }

            if ("ADMIN".equals(role)) {
                MDC.put("HOSPITAL_ID", id);
            }

        } catch (Exception ex) {
            MDC.put("ERROR_CODE", "INVALID_TOKEN");
            MDC.put("ERROR_REASON", ex.getMessage());
        }
    }
}