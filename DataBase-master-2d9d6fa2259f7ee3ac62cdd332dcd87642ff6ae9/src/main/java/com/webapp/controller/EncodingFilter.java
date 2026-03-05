package com.webapp.controller;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

// 统一处理字符编码和缓存控制的过滤器
@WebFilter("/*")
public class EncodingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String requestURI = httpRequest.getRequestURI();

        // 如果是静态资源，则不设置字符编码
        if (isStaticResource(requestURI)) {
            chain.doFilter(request, response);
            return;
        }

        // 设置请求和响应的字符编码
        httpRequest.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        // 检查是否为登录或注册相关页面，不设置缓存控制
        if (!isLoginPage(requestURI, httpRequest.getContextPath())) {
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

    private boolean isStaticResource(String requestURI) {
        return requestURI.endsWith(".css") ||
                requestURI.endsWith(".js") ||
                requestURI.endsWith(".png") ||
                requestURI.endsWith(".jpg") ||
                requestURI.endsWith(".jpeg") ||
                requestURI.endsWith(".gif") ||
                requestURI.endsWith(".ico") ||
                requestURI.endsWith(".woff") ||
                requestURI.endsWith(".woff2") ||
                requestURI.endsWith(".ttf") ||
                requestURI.endsWith(".eot");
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