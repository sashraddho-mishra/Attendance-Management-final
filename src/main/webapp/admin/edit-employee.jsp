<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Edit Employee - Employee Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="card">
        <div class="header-bar">
            <h1>Edit Employee</h1>
            <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">Back to Dashboard</a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <c:if test="${not empty employee}">
            <form action="${pageContext.request.contextPath}/admin/edit" method="post">
                <input type="hidden" name="id" value="${employee.id}">
                
                <div class="form-row">
                    <div>
                        <label for="name">Full Name</label>
                        <input type="text" id="name" name="name" required value="${employee.name}">
                    </div>
                    <div>
                        <label for="email">Email</label>
                        <input type="email" id="email" name="email" required value="${employee.email}">
                    </div>
                </div>

                <div class="form-row">
                    <div>
                        <label for="department">Department</label>
                        <select id="department" name="department" required>
                            <option value="">Select Department</option>
                            <option value="Engineering" ${employee.department == 'Engineering' ? 'selected' : ''}>Engineering</option>
                            <option value="HR" ${employee.department == 'HR' ? 'selected' : ''}>HR</option>
                            <option value="Finance" ${employee.department == 'Finance' ? 'selected' : ''}>Finance</option>
                            <option value="Marketing" ${employee.department == 'Marketing' ? 'selected' : ''}>Marketing</option>
                            <option value="Operations" ${employee.department == 'Operations' ? 'selected' : ''}>Operations</option>
                        </select>
                    </div>
                    <div>
                        <label for="salary">Salary (₹)</label>
                        <input type="number" id="salary" name="salary" step="0.01" required value="${employee.salary}">
                    </div>
                </div>

                <div class="form-row">
                    <div>
                        <label for="phone">Phone Number</label>
                        <input type="tel" id="phone" name="phone" required value="${employee.phone}">
                    </div>
                </div>

                <div>
                    <label for="address">Address</label>
                    <textarea id="address" name="address" rows="4" required>${employee.address}</textarea>
                </div>

                <button type="submit" class="btn btn-primary" style="width: auto;">Update Employee</button>
            </form>
        </c:if>
    </div>
</div>
</body>
</html>
