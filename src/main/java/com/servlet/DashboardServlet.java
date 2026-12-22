package com.servlet;

import com.bean.BorrowDao;
import com.bean.DashboardStats;
import com.bean.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * 数据报表控制器：汇总系统统计数据与 ECharts 图表数据
 */
@WebServlet(urlPatterns = {"/dashboard", "/home"})
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        BorrowDao borrowDao = new BorrowDao();
        try {
            DashboardStats stats = borrowDao.getDashboardStats();
            String statsJson = JsonUtil.statsToJson(stats);
            if ("json".equalsIgnoreCase(request.getParameter("format"))) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(statsJson);
                return;
            }
            request.setAttribute("stats", stats);
            request.setAttribute("statsJson", statsJson);
            request.setAttribute("activeMenu", "dashboard");
            request.getRequestDispatcher("/home.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载数据报表统计数据失败，请检查数据库连接。", e);
        }
    }
}
