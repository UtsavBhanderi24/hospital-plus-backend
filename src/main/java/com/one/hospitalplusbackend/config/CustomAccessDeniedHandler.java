package com.one.hospitalplusbackend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception
    ) throws IOException {

        log.error(
                "ACCESS_DENIED_403 | method={} | uri={} | remoteAddress={} | message={}",
                request.getMethod(),
                request.getRequestURI(),
                request.getRemoteAddr(),
                exception.getMessage()
        );

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");

        response.getWriter().write("""
                {
                  "success": false,
                  "message": "Access denied. You do not have permission to access this API.",
                  "data": null
                }
                """);
    }
}