package com.example.demo.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.util.UUID;

@Component
@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String requestId = UUID.randomUUID().toString();
        long startTime = System.currentTimeMillis();
        
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request, 1000);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);
        
        log.info("Request ID: {} | Method: {} | URI: {} | Remote Address: {}", 
                requestId, request.getMethod(), request.getRequestURI(), request.getRemoteAddr());
        
        try {
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            
            log.info("Request ID: {} | Status: {} | Duration: {}ms", 
                    requestId, response.getStatus(), duration);
            
            responseWrapper.copyBodyToResponse();
        }
    }
    
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator");
    }
}
