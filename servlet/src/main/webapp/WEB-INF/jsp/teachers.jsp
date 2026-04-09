<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="org.example.servlet.dao.TeacherDao.TeacherRow" %>
<!doctype html>
<html>
<head>
  <meta charset="utf-8"/>
  <title>教师 - Servlet 版本</title>
  <link rel="stylesheet" href="<%=request.getContextPath()%>/static/app.css"/>
</head>
<body>
<jsp:include page="_nav.jspf"/>

<h2>教师管理</h2>

<%
  Object err = request.getAttribute("error");
  if (err != null) {
%>
  <div class="error"><%= err %></div>
<%
  }
%>

<div class="card" style="max-width: 900px;">
  <form method="post" action="<%=request.getContextPath()%>/app/teachers">
    <div class="row">
      <label>工号</label><input name="teacherNo" placeholder="T0001"/>
    </div>
    <div class="row">
      <label>姓名</label><input name="name" placeholder="李老师"/>
    </div>
    <div class="row">
      <label>性别</label><input name="gender" placeholder="男/女"/>
    </div>
    <div class="row">
      <label>教研组</label><input name="deptGroup" placeholder="数学组"/>
    </div>
    <div class="row">
      <label>职称</label><input name="title" placeholder="高级教师"/>
    </div>
    <div class="row">
      <label>电话</label><input name="phone" placeholder="138****0000"/>
    </div>
    <div class="row">
      <button type="submit">新增教师</button>
    </div>
  </form>
</div>

<%
  List<TeacherRow> teachers = (List<TeacherRow>) request.getAttribute("teachers");
%>
<h3>教师列表</h3>
<table>
  <thead>
  <tr>
    <th>ID</th>
    <th>工号</th>
    <th>姓名</th>
    <th>性别</th>
    <th>教研组</th>
    <th>职称</th>
    <th>入职日期</th>
    <th>电话</th>
    <th>状态</th>
  </tr>
  </thead>
  <tbody>
  <%
    if (teachers != null) {
      for (TeacherRow t : teachers) {
  %>
  <tr>
    <td><%= t.id() %></td>
    <td><%= t.teacherNo() %></td>
    <td><%= t.name() %></td>
    <td><%= t.gender() %></td>
    <td><%= t.deptGroup() == null ? "" : t.deptGroup() %></td>
    <td><%= t.title() == null ? "" : t.title() %></td>
    <td><%= t.hireDate() == null ? "" : t.hireDate() %></td>
    <td><%= t.phone() == null ? "" : t.phone() %></td>
    <td><%= t.status() %></td>
  </tr>
  <%
      }
    }
  %>
  </tbody>
</table>

</body>
</html>

