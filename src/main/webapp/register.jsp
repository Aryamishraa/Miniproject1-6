<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>CampusFlow | Register</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"></head>
<body class="auth-page">
<main class="auth-shell">
  <section class="auth-visual"><div class="brand-mark">CF</div><h1>Join CampusFlow</h1><p>Build your semester with the right courses.</p></section>
  <section class="auth-card">
    <h2>Create student account</h2>
    <c:if test="${not empty error}"><div class="alert alert-error">${error}</div></c:if>
    <c:if test="${not empty success}"><div class="alert alert-success">${success}</div></c:if>
    <form id="registerForm" method="post" action="${pageContext.request.contextPath}/register">
      <label>Full name<input type="text" name="name" required></label>
      <label>Email address<input type="email" name="email" required></label>
      <label>Mobile number<input type="tel" name="mobile" pattern="[0-9]{10,15}" required></label>
      <label>Password<input type="password" name="password" id="password" minlength="8" required></label>
      <label>Confirm password<input type="password" name="confirmPassword" id="confirmPassword" required></label>
      <button class="btn primary" type="submit">Create account</button>
    </form>
    <p class="auth-link">Already registered? <a href="${pageContext.request.contextPath}/login">Sign in</a></p>
  </section>
</main>
<script src="https://code.jquery.com/jquery-3.7.1.min.js"></script><script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body></html>
