package com.example.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(2)
public class EnvironmentFilter implements Filter {

    private static final String ENV_HEADER = "X-Environment";
    private static final String ENV_KEY = "env";

    @Value("${spring.profiles.active:unknown}")
    private String activeProfile;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        httpResponse.setHeader(ENV_HEADER, activeProfile);
        MDC.put(ENV_KEY, activeProfile);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(ENV_KEY);
        }
    }
}