<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="org.example.servlet.dao.ClassDao.ClassRow" %>
<!doctype html>
<html>
<head>
  <meta charset="utf-8"/>
  <title>班级 - Servlet 版本</title>
  <link rel="stylesheet" href="<%=request.getContextPath()%>/static/app.css"/>
</head>
<body>
<jsp:include page="_nav.jspf"/>

<h2>班级管理</h2>

<%
  Object err = request.getAttribute("error");
  if (err != null) {
%>
  <div class="error"><%= err %></div>
<%
  }
%>

<div class="card" style="max-width: 900px;">
  <form method="post" action="<%=request.getContextPath()%>/app/classes">
    <div class="row">
      <label>班级名称</label><input name="className" placeholder="高一(1)班"/>
    </div>
    <div class="row">
      <label>年级</label><input name="grade" placeholder="高一"/>
    </div>
    <div class="row">
      <label>班主任</label><input name="headTeacher" placeholder="张老师"/>
    </div>
    <div class="row">
      <label>教室位置</label><input name="roomLocation" placeholder="A楼 301"/>
    </div>
    <div class="row">
      <label>容量</label><input name="capacity" placeholder="50"/>
    </div>
    <div class="row">
      <button type="submit">新增班级</button>
    </div>
  </form>
</div>

<%
  List<ClassRow> classes = (List<ClassRow>) request.getAttribute("classes");
%>
<h3>班级列表</h3>
<table>
  <thead>
  <tr>
    <th>ID</th>
    <th>班级</th>
    <th>年级</th>
    <th>班主任</th>
    <th>位置</th>
    <th>容量</th>
    <th>状态</th>
  </tr>
  </thead>
  <tbody>
  <%
    if (classes != null) {
      for (ClassRow c : classes) {
  %>
  <tr>
    <td><%= c.id() %></td>
    <td><%= c.className() %></td>
    <td><%= c.grade() %></td>
    <td><%= c.headTeacher() == null ? "" : c.headTeacher() %></td>
    <td><%= c.roomLocation() == null ? "" : c.roomLocation() %></td>
    <td><%= c.capacity() %></td>
    <td><%= c.status() %></td>
  </tr>
  <%
      }
    }
  %>
  </tbody>
</table>

</body>
</html>

