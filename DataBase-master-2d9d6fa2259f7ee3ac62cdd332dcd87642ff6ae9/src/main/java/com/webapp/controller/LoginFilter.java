package com.webapp.controller;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(urlPatterns = {"/order/*", "/product/*", "/user/*", "/report/*", "/shopping/*", "/cart"})
public class LoginFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession();

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String relativePath = requestURI.substring(contextPath.length());

        // 排除登录和注册页面，允许未登录用户访问
        if (relativePath.equals("/user/login.jsp") || relativePath.equals("/user/register.jsp") ||
                relativePath.equals("/user/login") || relativePath.equals("/user/register")) {
            chain.doFilter(request, response);
            return;
        }

        // 检查用户是否已登录
        if (session.getAttribute("user") == null) {
            // 如果未登录，重定向到登录页面
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/user/login.jsp");
            return;
        }

        // 如果已登录，继续执行请求
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}