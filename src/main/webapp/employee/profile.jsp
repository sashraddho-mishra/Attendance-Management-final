<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>My Profile - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="card">
        <div class="header-bar">
            <h1>My Profile</h1>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary btn-sm">Logout</a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <c:if test="${not empty employee}">
            <dl class="profile-grid">
                <dt>Employee ID</dt><dd>${employee.id}</dd>
                <dt>Name</dt><dd>${employee.name}</dd>
                <dt>Email</dt><dd>${employee.email}</dd>
                <dt>Department</dt><dd>${employee.department}</dd>
                <dt>Salary</dt>
                <dd><fmt:formatNumber value="${employee.salary}" type="currency" currencySymbol="₹"/></dd>
                <dt>Phone</dt><dd>${employee.phone}</dd>
                <dt>Address</dt><dd>${employee.address}</dd>
                <dt>Last Updated</dt>
                <dd><fmt:formatDate value="${employee.updatedAt}" pattern="dd MMM yyyy HH:mm"/></dd>
            </dl>
        </c:if>
    </div>
</div>
</body>
</html>
