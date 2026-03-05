package com.webapp.controller;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class CacheControlFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();

        // 检查是否为登录或注册相关页面
        if (!isLoginPage(requestURI, contextPath)) {
            // 对于非登录/注册页面，设置不缓存
            setNoCacheHeaders(httpResponse);
        }

        chain.doFilter(request, response);
    }

    private boolean isLoginPage(String requestURI, String contextPath) {
        String relativePath = requestURI.substring(contextPath.length());
        return relativePath.contains("/user/login") ||
                relativePath.contains("/user/register") ||
                relativePath.equals("/user/login.jsp") ||
                relativePath.equals("/user/register.jsp") ||
                relativePath.equals("/login") ||
                relativePath.equals("/register");
    }

    private void setNoCacheHeaders(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
    }

    @Override
    public void destroy() {
    }
}