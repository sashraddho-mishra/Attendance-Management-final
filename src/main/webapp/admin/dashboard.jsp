<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Dashboard - Employee Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="card">
        <div class="header-bar">
            <h1>Employee Dashboard</h1>
            <div style="display:flex; gap:12px;">
                <a href="${pageContext.request.contextPath}/admin/add" class="btn btn-success">+ Add Employee</a>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary">Logout</a>
            </div>
        </div>

        <c:if test="${not empty success}">
            <div class="alert alert-success">${success}</div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <%-- Summary row --%>
        <div class="table-meta">
            <span>Total employees: <strong>${totalRecords}</strong></span>
            <span>Page <strong>${currentPage}</strong> of <strong>${totalPages}</strong> &nbsp;|&nbsp; ${pageSize} per page</span>
        </div>

        <div class="table-container">
            <table>
                <thead>
                    <tr>
                        <%-- Non-sortable --%>
                        <th>ID</th>

                        <%-- Sortable: Name --%>
                        <th>
                            <a class="sort-link ${sort == 'name' ? 'sort-active' : ''}"
                               href="?sort=name&order=${sort == 'name' ? nextOrder : 'ASC'}&page=1">
                                Name
                                <c:choose>
                                    <c:when test="${sort == 'name' && order == 'ASC'}">&#9650;</c:when>
                                    <c:when test="${sort == 'name' && order == 'DESC'}">&#9660;</c:when>
                                    <c:otherwise><span class="sort-idle">&#8597;</span></c:otherwise>
                                </c:choose>
                            </a>
                        </th>

                        <th>Email</th>

                        <%-- Sortable: Department --%>
                        <th>
                            <a class="sort-link ${sort == 'department' ? 'sort-active' : ''}"
                               href="?sort=department&order=${sort == 'department' ? nextOrder : 'ASC'}&page=1">
                                Department
                                <c:choose>
                                    <c:when test="${sort == 'department' && order == 'ASC'}">&#9650;</c:when>
                                    <c:when test="${sort == 'department' && order == 'DESC'}">&#9660;</c:when>
                                    <c:otherwise><span class="sort-idle">&#8597;</span></c:otherwise>
                                </c:choose>
                            </a>
                        </th>

                        <%-- Sortable: Salary --%>
                        <th>
                            <a class="sort-link ${sort == 'salary' ? 'sort-active' : ''}"
                               href="?sort=salary&order=${sort == 'salary' ? nextOrder : 'ASC'}&page=1">
                                Salary
                                <c:choose>
                                    <c:when test="${sort == 'salary' && order == 'ASC'}">&#9650;</c:when>
                                    <c:when test="${sort == 'salary' && order == 'DESC'}">&#9660;</c:when>
                                    <c:otherwise><span class="sort-idle">&#8597;</span></c:otherwise>
                                </c:choose>
                            </a>
                        </th>

                        <th>Phone</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty employees}">
                            <tr><td colspan="7" class="empty-msg">No employees found.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="emp" items="${employees}">
                                <tr>
                                    <td>${emp.id}</td>
                                    <td>${emp.name}</td>
                                    <td>${emp.email}</td>
                                    <td><span class="badge">${emp.department}</span></td>
                                    <td><fmt:formatNumber value="${emp.salary}" type="currency" currencySymbol="&#8377;"/></td>
                                    <td>${emp.phone}</td>
                                    <td class="actions">
                                        <a href="${pageContext.request.contextPath}/admin/edit?id=${emp.id}"
                                           class="btn btn-secondary btn-sm">Edit</a>
                                        <a href="${pageContext.request.contextPath}/admin/delete?id=${emp.id}"
                                           class="btn btn-danger btn-sm"
                                           onclick="return confirm('Delete ${emp.name}?');">Delete</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>

        <%-- Pagination controls --%>
        <c:if test="${totalPages > 1}">
            <div class="pagination">
                <%-- Previous --%>
                <c:choose>
                    <c:when test="${currentPage > 1}">
                        <a href="?sort=${sort}&order=${order}&page=${currentPage - 1}" class="page-btn">&lsaquo; Prev</a>
                    </c:when>
                    <c:otherwise>
                        <span class="page-btn disabled">&lsaquo; Prev</span>
                    </c:otherwise>
                </c:choose>

                <%-- Page numbers --%>
                <c:forEach begin="1" end="${totalPages}" var="p">
                    <c:choose>
                        <c:when test="${p == currentPage}">
                            <span class="page-btn active">${p}</span>
                        </c:when>
                        <c:otherwise>
                            <a href="?sort=${sort}&order=${order}&page=${p}" class="page-btn">${p}</a>
                        </c:otherwise>
                    </c:choose>
                </c:forEach>

                <%-- Next --%>
                <c:choose>
                    <c:when test="${currentPage < totalPages}">
                        <a href="?sort=${sort}&order=${order}&page=${currentPage + 1}" class="page-btn">Next &rsaquo;</a>
                    </c:when>
                    <c:otherwise>
                        <span class="page-btn disabled">Next &rsaquo;</span>
                    </c:otherwise>
                </c:choose>
            </div>
        </c:if>

    </div>
</div>
</body>
</html>
