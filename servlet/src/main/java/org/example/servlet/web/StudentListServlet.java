package org.example.servlet.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.servlet.dao.StudentDao;
import org.example.servlet.db.Db;

import java.io.IOException;

public class StudentListServlet extends HttpServlet {
    private StudentDao studentDao;

    @Override
    public void init() {
        studentDao = new StudentDao(Db.dataSource());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("students", studentDao.listTop50());
            req.getRequestDispatcher("/WEB-INF/jsp/students.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}

