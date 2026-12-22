package com.servlet;

import com.bean.Book;
import com.bean.BookDao;
import com.bean.JsonUtil;
import com.bean.PageResult;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.format.DateTimeParseException;

/**
 * 图书管理控制器（多级映射）
 * <ul>
 *   <li>GET  /books 或 /books/list   ：分页查询图书列表</li>
 *   <li>GET  /books/available        ：分页查询可借阅图书 JSON（供新增借阅弹窗使用）</li>
 *   <li>GET  /books/get?id=xxx       ：查询单本图书 JSON（用于弹窗回填）</li>
 *   <li>POST /books/add              ：新增图书</li>
 *   <li>POST /books/update           ：编辑更新图书信息</li>
 *   <li>POST /books/delete           ：删除指定图书</li>
 * </ul>
 */
@WebServlet(urlPatterns = {"/books", "/books/*"})
public class BookServlet extends HttpServlet {

    private final BookDao bookDao = new BookDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = ServletHelper.subPath(request);

        try {
            switch (path) {
                case "/list" -> handleList(request, response);
                case "/available" -> handleAvailable(request, response);
                case "/get" -> handleGet(request, response);
                case "/delete" -> handleDelete(request, response);
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应的图书接口：" + path);
            }
        } catch (SQLException e) {
            throw new ServletException("图书查询操作失败，请检查数据库连接。", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = ServletHelper.subPath(request);

        try {
            switch (path) {
                case "/add" -> handleAdd(request, response);
                case "/update" -> handleUpdate(request, response);
                case "/delete" -> handleDelete(request, response);
                case "/list" -> handleList(request, response);
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应的图书接口：" + path);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            ServletHelper.flash(request, "error", "ISBN 已存在或数据违反约束（如存在关联借阅记录），请检查后重试。");
            response.sendRedirect(request.getContextPath() + "/books/list");
        } catch (SQLException e) {
            throw new ServletException("图书信息操作失败，请检查数据库及输入内容。", e);
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String keyword = ServletHelper.trim(request.getParameter("keyword"));
        if (keyword.isEmpty()) {
            keyword = ServletHelper.trim(request.getParameter("search"));
        }
        int page = ServletHelper.parseInt(request.getParameter("page"), 1, 1, 100000);
        int pageSize = ServletHelper.parseInt(request.getParameter("limit"), 10, 1, 100);

        PageResult<Book> pageResult = bookDao.selectPage(keyword, false, page, pageSize);
        ServletHelper.consumeFlash(request);
        request.setAttribute("pageResult", pageResult);
        request.setAttribute("keyword", keyword);
        request.setAttribute("activeMenu", "books");
        request.getRequestDispatcher("/books.jsp").forward(request, response);
    }

    /** 分页返回可借阅图书（available_copies > 0）JSON 数据 */
    private void handleAvailable(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String keyword = ServletHelper.trim(request.getParameter("keyword"));
        int page = ServletHelper.parseInt(request.getParameter("page"), 1, 1, 100000);
        int pageSize = ServletHelper.parseInt(request.getParameter("limit"), 6, 1, 50);

        PageResult<Book> pageResult = bookDao.selectPage(keyword, true, page, pageSize);
        ServletHelper.writeJson(response, HttpServletResponse.SC_OK, JsonUtil.bookPageToJson(pageResult));
    }

    private void handleGet(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Long id = ServletHelper.parseLong(request.getParameter("id"));
        if (id == null) {
            ServletHelper.writeJsonResult(response, HttpServletResponse.SC_BAD_REQUEST, false, "缺少图书编号。");
            return;
        }
        Book book = bookDao.findById(id);
        if (book == null) {
            ServletHelper.writeJsonResult(response, HttpServletResponse.SC_NOT_FOUND, false, "图书不存在。");
            return;
        }
        ServletHelper.writeJson(response, HttpServletResponse.SC_OK,
                "{\"ok\":true,\"data\":" + JsonUtil.toJson(book) + "}");
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Book book;
        try {
            book = parseBook(request, false);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            ServletHelper.flash(request, "error", "添加失败：" + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/books/list");
            return;
        }

        if (book.getTitle().isEmpty() || book.getAuthor().isEmpty()) {
            ServletHelper.flash(request, "error", "书名和作者为必填项。");
            response.sendRedirect(request.getContextPath() + "/books/list");
            return;
        }
        if (book.getAvailableCopies() > book.getTotalCopies()) {
            ServletHelper.flash(request, "error", "可借册数不能大于馆藏总册数。");
            response.sendRedirect(request.getContextPath() + "/books/list");
            return;
        }

        int added = bookDao.addBook(book);
        if (added > 0) {
            ServletHelper.flash(request, "success", "成功添加图书《" + book.getTitle() + "》。");
        } else {
            ServletHelper.flash(request, "error", "添加图书失败，请稍后重试。");
        }
        response.sendRedirect(request.getContextPath() + "/books/list");
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Book book;
        try {
            book = parseBook(request, true);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            ServletHelper.flash(request, "error", "更新失败：" + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/books/list");
            return;
        }

        if (book.getId() == null || book.getTitle().isEmpty() || book.getAuthor().isEmpty()) {
            ServletHelper.flash(request, "error", "图书编号、书名和作者不能为空。");
            response.sendRedirect(request.getContextPath() + "/books/list");
            return;
        }
        if (book.getAvailableCopies() > book.getTotalCopies()) {
            ServletHelper.flash(request, "error", "可借册数不能大于馆藏总册数。");
            response.sendRedirect(request.getContextPath() + "/books/list");
            return;
        }

        int updated = bookDao.updateBook(book);
        if (updated > 0) {
            ServletHelper.flash(request, "success", "图书《" + book.getTitle() + "》信息已更新。");
        } else {
            ServletHelper.flash(request, "error", "未找到编号为 " + book.getId() + " 的图书。");
        }
        response.sendRedirect(request.getContextPath() + "/books/list");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Long id;
        try {
            id = ServletHelper.parseLong(request.getParameter("id"));
        } catch (NumberFormatException e) {
            ServletHelper.flash(request, "error", "图书编号格式无效。");
            response.sendRedirect(request.getContextPath() + "/books/list");
            return;
        }
        if (id == null) {
            ServletHelper.flash(request, "error", "缺少要删除的图书编号。");
            response.sendRedirect(request.getContextPath() + "/books/list");
            return;
        }

        try {
            int deleted = bookDao.deleteBook(id);
            if (deleted > 0) {
                ServletHelper.flash(request, "success", "图书记录已删除。");
            } else {
                ServletHelper.flash(request, "error", "删除失败，图书记录可能不存在。");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            ServletHelper.flash(request, "error", "该图书存在借阅记录，请先在借阅管理中处理相关记录后再删除。");
        }
        response.sendRedirect(request.getContextPath() + "/books/list");
    }

    private Book parseBook(HttpServletRequest request, boolean requireId) {
        Book book = new Book();
        if (requireId) {
            book.setId(ServletHelper.parseLong(request.getParameter("id")));
        }
        book.setIsbn(ServletHelper.trim(request.getParameter("isbn")));
        book.setTitle(ServletHelper.trim(request.getParameter("title")));
        book.setAuthor(ServletHelper.trim(request.getParameter("author")));
        book.setPublisher(ServletHelper.trim(request.getParameter("publisher")));
        book.setPublishDate(ServletHelper.parseDate(request.getParameter("publishDate")));
        book.setCategory(ServletHelper.trim(request.getParameter("category")));

        int totalCopies = ServletHelper.parseInt(request.getParameter("totalCopies"), 1, 0, 100000);
        String availParam = request.getParameter("availableCopies");
        int availableCopies = (availParam == null || availParam.trim().isEmpty())
                ? totalCopies
                : ServletHelper.parseInt(availParam, totalCopies, 0, 100000);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(availableCopies);
        return book;
    }
}
