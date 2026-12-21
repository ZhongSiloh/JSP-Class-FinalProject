package com.servlet;

import com.bean.Book;
import com.bean.BookDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

@WebServlet("/books")
public class BookServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest request,
                           HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");
        BookDao bookDao = new BookDao();
        try {
            if (action == null) {
                request.setAttribute("books", bookDao.selectBooks(request.getParameter("search")));
                request.getRequestDispatcher("/bookInfo.jsp").forward(request, response);
                return;
            }

            int result;
            if ("add".equals(action)) {
                result = bookDao.addBook(createBook(request));
            } else if ("update".equals(action)) {
                result = bookDao.updateBook(createBook(request));
            } else if ("delete".equals(action)) {
                result = bookDao.deleteBook(Long.valueOf(request.getParameter("id")));
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "不支持的图书操作。");
                return;
            }

            if (result > 0) {
                response.sendRedirect(request.getContextPath() + "/bookInfo.jsp");
            } else {
                response.getWriter().print("操作失败，图书记录可能不存在，请返回重试。");
            }
        } catch (NumberFormatException | java.time.format.DateTimeParseException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "图书编号、日期或册数格式无效。");
        } catch (ClassNotFoundException | SQLException e) {
            throw new ServletException("图书信息操作失败，请检查数据库、ISBN 是否重复及馆藏册数设置。", e);
        }
    }

    private Book createBook(HttpServletRequest request) {
        Book book = new Book();
        String id = request.getParameter("id");
        if (id != null && !id.isEmpty()) {
            book.setId(Long.valueOf(id));
        }
        book.setIsbn(request.getParameter("isbn"));
        book.setTitle(request.getParameter("title"));
        book.setAuthor(request.getParameter("author"));
        book.setPublisher(request.getParameter("publisher"));

        String publishDate = request.getParameter("publishDate");
        book.setPublishDate(publishDate == null || publishDate.isEmpty() ? null : LocalDate.parse(publishDate));

        book.setCategory(request.getParameter("category"));
        String totalCopies = request.getParameter("totalCopies");
        book.setTotalCopies(totalCopies == null || totalCopies.isEmpty() ? null : Integer.valueOf(totalCopies));
        String availableCopies = request.getParameter("availableCopies");
        book.setAvailableCopies(availableCopies == null || availableCopies.isEmpty()
                ? null : Integer.valueOf(availableCopies));
        return book;
    }
}
