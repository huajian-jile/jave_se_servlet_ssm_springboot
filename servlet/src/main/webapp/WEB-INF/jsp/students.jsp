<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="org.example.servlet.dao.StudentDao.StudentRow" %>
<!doctype html>
<html>
<head>
  <meta charset="utf-8"/>
  <title>学生 - Servlet 版本</title>
  <link rel="stylesheet" href="<%=request.getContextPath()%>/static/app.css"/>
</head>
<body>
<jsp:include page="_nav.jspf"/>

<h2>学生列表（Top 50）</h2>
<%
    List<StudentRow> students = (List<StudentRow>) request.getAttribute("students");
%>
<table>
  <thead>
  <tr>
    <th>ID</th>
    <th>学号</th>
    <th>姓名</th>
    <th>性别</th>
    <th>班级</th>
  </tr>
  </thead>
  <tbody>
  <%
    if (students != null) {
      for (StudentRow s : students) {
  %>
  <tr>
    <td><%= s.id() %></td>
    <td><%= s.studentNo() %></td>
    <td><%= s.name() %></td>
    <td><%= s.gender() %></td>
    <td><%= s.className() == null ? "" : s.className() %></td>
  </tr>
  <%
      }
    }
  %>
  </tbody>
</table>

</body>
</html>

