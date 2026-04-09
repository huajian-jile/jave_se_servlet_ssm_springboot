<%@ page contentType="text/html;charset=UTF-8" %>
<%
    Object u = session.getAttribute("user");
    if (u == null) {
        response.sendRedirect(request.getContextPath() + "/login");
    } else {
        response.sendRedirect(request.getContextPath() + "/app/students");
    }
%>

