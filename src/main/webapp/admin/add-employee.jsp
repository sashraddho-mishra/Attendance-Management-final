<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Add Employee - Employee Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="card">
        <div class="header-bar">
            <h1>Add New Employee</h1>
            <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">Back to Dashboard</a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/admin/add" method="post">

            <h3 class="section-heading">Employee Details</h3>

            <div class="form-row">
                <div>
                    <label for="name">Full Name</label>
                    <input type="text" id="name" name="name" required value="${param.name}">
                </div>
                <div>
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" required value="${param.email}">
                </div>
            </div>

            <div class="form-row">
                <div>
                    <label for="department">Department</label>
                    <select id="department" name="department" required>
                        <option value="">Select Department</option>
                        <option value="Engineering" ${param.department == 'Engineering' ? 'selected' : ''}>Engineering</option>
                        <option value="HR" ${param.department == 'HR' ? 'selected' : ''}>HR</option>
                        <option value="Finance" ${param.department == 'Finance' ? 'selected' : ''}>Finance</option>
                        <option value="Marketing" ${param.department == 'Marketing' ? 'selected' : ''}>Marketing</option>
                        <option value="Operations" ${param.department == 'Operations' ? 'selected' : ''}>Operations</option>
                        <option value="IT" ${param.department == 'IT' ? 'selected' : ''}>IT</option>
                        <option value="Sales" ${param.department == 'Sales' ? 'selected' : ''}>Sales</option>
                    </select>
                </div>
                <div>
                    <label for="salary">Salary (&#8377;)</label>
                    <input type="number" id="salary" name="salary" step="0.01" min="0" required value="${param.salary}">
                </div>
            </div>

            <div class="form-row">
                <div>
                    <label for="phone">Phone Number</label>
                    <input type="tel" id="phone" name="phone" required value="${param.phone}">
                </div>
            </div>

            <div>
                <label for="address">Address</label>
                <textarea id="address" name="address" rows="3" required>${param.address}</textarea>
            </div>

            <h3 class="section-heading" style="margin-top: 12px;">Login Credentials</h3>
            <p class="section-hint">These credentials will be used by the employee to log in.</p>

            <div class="form-row">
                <div>
                    <label for="username">Username</label>
                    <input type="text" id="username" name="username" required
                           autocomplete="off" value="${param.username}"
                           placeholder="e.g. john.doe">
                </div>
                <div>
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" required
                           autocomplete="new-password" minlength="6"
                           placeholder="Minimum 6 characters">
                </div>
            </div>

            <button type="submit" class="btn btn-primary" style="width: auto; margin-top: 8px;">Add Employee</button>
        </form>
    </div>
</div>
</body>
</html>
