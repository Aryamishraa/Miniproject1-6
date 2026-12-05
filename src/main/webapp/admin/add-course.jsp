<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Add Course</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"></head>
<body><div class="app-shell"><aside class="sidebar"><div class="brand"><div class="brand-mark">CF</div><span>CampusFlow</span></div><nav><a href="${pageContext.request.contextPath}/admin/dashboard">Overview</a><a class="active" href="${pageContext.request.contextPath}/admin/courses">Courses</a></nav></aside>
<main class="content"><header class="topbar"><div><p class="eyebrow">Course management</p><h1>Add course</h1></div></header>
<c:if test="${not empty error}"><div class="alert alert-error">${error}</div></c:if>
<form id="courseForm" class="form-card" method="post" action="${pageContext.request.contextPath}/admin/courses"><input type="hidden" name="action" value="add">
<label>Course name<input name="name" required></label><label>Instructor<input name="instructor" required></label><div class="form-row"><label>Duration (weeks)<input type="number" name="duration" min="1" required></label><label>Total seats<input type="number" name="totalSeats" min="0" required></label><label>Available seats<input type="number" name="availableSeats" min="0" required></label></div>
<div class="form-actions"><a class="btn secondary" href="${pageContext.request.contextPath}/admin/courses">Cancel</a><button class="btn primary" type="submit">Save course</button></div></form></main></div><script src="https://code.jquery.com/jquery-3.7.1.min.js"></script><script src="${pageContext.request.contextPath}/assets/js/app.js"></script></body></html>
