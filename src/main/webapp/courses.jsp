<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>CampusFlow | Courses</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"></head>
<body><div class="app-shell">
<aside class="sidebar"><div class="brand"><div class="brand-mark">CF</div><span>CampusFlow</span></div><nav><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a><a class="active" href="${pageContext.request.contextPath}/courses">Find courses</a><a href="${pageContext.request.contextPath}/my-courses">My courses</a></nav>
<form method="post" action="${pageContext.request.contextPath}/logout"><button class="logout" type="submit">Sign out</button></form></aside>
<main class="content"><header class="topbar"><div><p class="eyebrow">Course catalogue</p><h1>Find your next class</h1></div><div class="avatar">${sessionScope.studentName.substring(0,1)}</div></header>
<c:if test="${not empty error}"><div class="alert alert-error">${error}</div></c:if>
<c:if test="${not empty flash}"><div class="alert ${flash.startsWith('success') ? 'alert-success':'alert-error'}">${flash.substring(flash.indexOf(':')+1)}</div><c:set var="flash" value="" scope="session"/></c:if>
<form class="filters" method="get" action="${pageContext.request.contextPath}/courses">
<input id="courseSearch" type="search" name="search" value="${param.search}" placeholder="Search courses or instructors">
<select name="duration"><option value="">Any duration</option><option value="10" ${param.duration=='10'?'selected':''}>10 weeks</option><option value="12" ${param.duration=='12'?'selected':''}>12 weeks</option><option value="14" ${param.duration=='14'?'selected':''}>14 weeks</option><option value="15" ${param.duration=='15'?'selected':''}>15 weeks</option><option value="16" ${param.duration=='16'?'selected':''}>16 weeks</option><option value="18" ${param.duration=='18'?'selected':''}>18 weeks</option><option value="20" ${param.duration=='20'?'selected':''}>20 weeks</option></select>
<label class="check"><input type="checkbox" name="available" value="true" ${param.available=='true'?'checked':''}> Available only</label>
<select name="sort"><option value="name" ${param.sort=='name'?'selected':''}>Sort: name</option><option value="duration" ${param.sort=='duration'?'selected':''}>Sort: duration</option><option value="seats" ${param.sort=='seats'?'selected':''}>Sort: seats</option></select>
<button class="btn primary" type="submit">Apply</button></form>
<section class="course-grid"><c:choose><c:when test="${empty courses}"><p class="empty">No courses match your filters.</p></c:when><c:otherwise>
<c:forEach var="course" items="${courses}"><article class="course-card" data-course-id="${course.id}">
<div class="course-accent"></div><p class="eyebrow">${course.instructor}</p><h3>${course.name}</h3><div class="course-meta"><span>${course.duration} weeks</span><span class="seat-count">${course.availableSeats} seats</span></div>
<c:choose><c:when test="${registeredCourseIds.contains(course.id)}"><button class="btn registered" disabled>Registered</button></c:when><c:when test="${course.availableSeats == 0}"><button class="btn registered" disabled>Course full</button></c:when><c:otherwise><form method="post" action="${pageContext.request.contextPath}/register-course"><input type="hidden" name="courseId" value="${course.id}"><button class="btn primary" type="submit">Register</button></form></c:otherwise></c:choose>
</article></c:forEach></c:otherwise></c:choose></section>
</main></div><script src="https://code.jquery.com/jquery-3.7.1.min.js"></script><script src="${pageContext.request.contextPath}/assets/js/app.js"></script></body></html>
