package org.example.servlet.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.servlet.dao.TeacherDao;
import org.example.servlet.db.Db;

import java.io.IOException;

public class TeacherServlet extends HttpServlet {
    private TeacherDao dao;

    @Override
    public void init() {
        dao = new TeacherDao(Db.dataSource());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("teachers", dao.listAll());
            req.getRequestDispatcher("/WEB-INF/jsp/teachers.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String teacherNo = trim(req.getParameter("teacherNo"));
        String name = trim(req.getParameter("name"));
        String gender = trim(req.getParameter("gender"));
        String deptGroup = trim(req.getParameter("deptGroup"));
        String title = trim(req.getParameter("title"));
        String phone = trim(req.getParameter("phone"));

        if (teacherNo.isBlank() || name.isBlank()) {
            req.setAttribute("error", "工号/姓名不能为空");
            doGet(req, resp);
            return;
        }
        if (gender.isBlank()) gender = "男";

        try {
            dao.create(teacherNo, name, gender, deptGroup, title, phone);
            resp.sendRedirect(req.getContextPath() + "/app/teachers");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}

