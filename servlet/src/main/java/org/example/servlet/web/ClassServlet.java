package org.example.servlet.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.servlet.dao.ClassDao;
import org.example.servlet.db.Db;

import java.io.IOException;

public class ClassServlet extends HttpServlet {
    private ClassDao classDao;

    @Override
    public void init() {
        classDao = new ClassDao(Db.dataSource());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("classes", classDao.listAll());
            req.getRequestDispatcher("/WEB-INF/jsp/classes.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String className = trim(req.getParameter("className"));
        String grade = trim(req.getParameter("grade"));
        String headTeacher = trim(req.getParameter("headTeacher"));
        String roomLocation = trim(req.getParameter("roomLocation"));
        int capacity = parseInt(req.getParameter("capacity"), 50);

        if (className.isBlank() || grade.isBlank()) {
            req.setAttribute("error", "班级名称/年级不能为空");
            doGet(req, resp);
            return;
        }

        try {
            classDao.create(className, grade, headTeacher, roomLocation, capacity);
            resp.sendRedirect(req.getContextPath() + "/app/classes");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static int parseInt(String s, int dft) {
        try {
            return Integer.parseInt(s);
        } catch (Exception ignored) {
            return dft;
        }
    }
}

