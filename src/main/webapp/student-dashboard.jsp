<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>CampusFlow | Dashboard</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"></head>
<body><div class="app-shell">
<aside class="sidebar"><div class="brand"><div class="brand-mark">CF</div><span>CampusFlow</span></div>
<nav><a class="active" href="${pageContext.request.contextPath}/dashboard">Dashboard</a><a href="${pageContext.request.contextPath}/courses">Find courses</a><a href="${pageContext.request.contextPath}/my-courses">My courses</a></nav>
<form method="post" action="${pageContext.request.contextPath}/logout"><button class="logout" type="submit">Sign out</button></form></aside>
<main class="content"><header class="topbar"><div><p class="eyebrow">Student portal</p><h1>Welcome, ${sessionScope.studentName}</h1></div><div class="avatar">${sessionScope.studentName.substring(0,1)}</div></header>
<c:if test="${not empty error}"><div class="alert alert-error">${error}</div></c:if>
<section class="stats"><article><span>Total courses</span><strong>${totalCourses}</strong></article><article><span>My courses</span><strong>${myCoursesCount}</strong></article><article><span>Available now</span><strong>${availableCoursesCount}</strong></article></section>
<section class="panel"><div class="panel-head"><div><p class="eyebrow">Up next</p><h2>Recent registrations</h2></div><a class="btn secondary" href="${pageContext.request.contextPath}/my-courses">View all</a></div>
<div class="course-grid"><c:choose><c:when test="${empty recentRegistrations}"><p class="empty">You haven't registered for a course yet.</p></c:when><c:otherwise>
<c:forEach var="r" items="${recentRegistrations}"><article class="course-card"><div class="course-accent"></div><p class="eyebrow">${r.instructor}</p><h3>${r.courseName}</h3><p>${r.duration} weeks</p></article></c:forEach></c:otherwise></c:choose></div></section>
</main></div><script src="https://code.jquery.com/jquery-3.7.1.min.js"></script><script src="${pageContext.request.contextPath}/assets/js/app.js"></script></body></html>
