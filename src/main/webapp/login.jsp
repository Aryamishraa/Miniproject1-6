<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>CampusFlow | Sign in</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"></head>
<body class="auth-page">
<main class="auth-shell">
  <section class="auth-visual"><div class="brand-mark">CF</div><h1>CampusFlow</h1><p>Your academic journey, beautifully organized.</p></section>
  <section class="auth-card">
    <h2>Welcome back</h2><p class="muted">Sign in to continue</p>
    <c:if test="${not empty error}"><div class="alert alert-error">${error}</div></c:if>
    <form id="loginForm" method="post" action="${pageContext.request.contextPath}/login">
      <label>Email address<input type="email" name="email" required></label>
      <label>Password<input type="password" name="password" required></label>
      <button class="btn primary" type="submit">Sign in</button>
    </form>
    <p class="auth-link">New student? <a href="${pageContext.request.contextPath}/register">Create an account</a></p>
  </section>
</main>
<script src="https://code.jquery.com/jquery-3.7.1.min.js"></script><script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body></html>
