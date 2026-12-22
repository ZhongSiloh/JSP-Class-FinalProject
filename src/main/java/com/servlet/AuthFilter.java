package com.servlet;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 登录鉴权过滤器：拦截后台管理页面与业务 Servlet，未登录时重定向到登录页。
 */
@WebFilter(urlPatterns = {
        "/portal.jsp",
        "/dashboard", "/home", "/home.jsp",
        "/readers", "/readers/*", "/readers.jsp",
        "/books", "/books/*", "/books.jsp",
        "/borrows", "/borrows/*", "/borrows.jsp",
        "/profile", "/profile/*", "/profile.jsp"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("currentReader") != null) {
            chain.doFilter(request, response);
            return;
        }

        String accept = request.getHeader("Accept");
        String xrw = request.getHeader("X-Requested-With");
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(xrw)
                || (accept != null && accept.contains("application/json"));
        if (isAjax) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"登录已过期，请重新登录。\"}");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }
}
