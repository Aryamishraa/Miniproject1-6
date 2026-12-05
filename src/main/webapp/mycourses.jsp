<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>CampusFlow | My Courses</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"></head>
<body><div class="app-shell"><aside class="sidebar"><div class="brand"><div class="brand-mark">CF</div><span>CampusFlow</span></div><nav><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a><a href="${pageContext.request.contextPath}/courses">Find courses</a><a class="active" href="${pageContext.request.contextPath}/my-courses">My courses</a></nav><form method="post" action="${pageContext.request.contextPath}/logout"><button class="logout" type="submit">Sign out</button></form></aside>
<main class="content"><header class="topbar"><div><p class="eyebrow">My learning</p><h1>Registered courses</h1></div><div class="avatar">${sessionScope.studentName.substring(0,1)}</div></header>
<c:if test="${not empty error}"><div class="alert alert-error">${error}</div></c:if>
<section class="panel"><table><thead><tr><th>Course</th><th>Instructor</th><th>Duration</th><th>Registered</th></tr></thead><tbody>
<c:choose><c:when test="${empty registrations}"><tr><td colspan="4" class="empty">No registered courses.</td></tr></c:when><c:otherwise><c:forEach var="r" items="${registrations}"><tr><td><strong>${r.courseName}</strong></td><td>${r.instructor}</td><td>${r.duration} weeks</td><td>${r.registrationDate}</td></tr></c:forEach></c:otherwise></c:choose>
</tbody></table></section></main></div></body></html>
