package org.example.servlet.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.servlet.dao.UserDao;
import org.example.servlet.db.Db;

import java.io.IOException;

public class LoginServlet extends HttpServlet {
    private UserDao userDao;

    @Override
    public void init() {
        userDao = new UserDao(Db.dataSource());
    }

    // 最原始的 doGet / doPost
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String password = trim(req.getParameter("password"));

        if (username.isBlank() || password.isBlank()) {
            req.setAttribute("error", "用户名或密码不能为空");
            req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
            return;
        }

        try {
            UserDao.User u = userDao.findByUsernamePassword(username, password);
            if (u == null) {
                req.setAttribute("error", "用户名或密码错误");
                req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
                return;
            }
            req.getSession().setAttribute("user", u);
            resp.sendRedirect(req.getContextPath() + "/app/students");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}

