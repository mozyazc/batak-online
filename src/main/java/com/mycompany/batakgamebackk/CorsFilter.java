package com.mycompany.batakgamebackk;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class CorsFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse resp = (HttpServletResponse) response;
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");

        if (request instanceof jakarta.servlet.http.HttpServletRequest r
                && "OPTIONS".equalsIgnoreCase(r.getMethod())) {
            resp.setStatus(200);
            return;
        }
        chain.doFilter(request, response);
    }
}
