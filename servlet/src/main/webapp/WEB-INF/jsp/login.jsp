<%@ page contentType="text/html;charset=UTF-8" %>
<!doctype html>
<html>
<head>
  <meta charset="utf-8"/>
  <title>登录 - Servlet 版本</title>
  <link rel="stylesheet" href="<%=request.getContextPath()%>/static/app.css"/>
</head>
<body>
<div class="card">
  <h2>登录（最原始 doGet/doPost）</h2>
  <%
    Object err = request.getAttribute("error");
    if (err != null) {
  %>
    <div class="error"><%= err %></div>
  <%
    }
  %>
  <form method="post" action="<%=request.getContextPath()%>/login">
    <div class="row">
      <label>用户名</label>
      <input name="username" value="admin" />
    </div>
    <div class="row">
      <label>密码</label>
      <input name="password" type="password" value="admin" />
    </div>
    <div class="row">
      <button type="submit">登录</button>
    </div>
  </form>
</div>
</body>
</html>

