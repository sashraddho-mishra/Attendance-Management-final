package com.ems.servlet;

import com.ems.dao.EmployeeDAO;
import com.ems.dao.UserDAO;
import com.ems.model.Employee;
import com.ems.util.EmailUtil;
import com.ems.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "EmployeeAddServlet", urlPatterns = {"/admin/add"})
public class EmployeeAddServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(EmployeeAddServlet.class.getName());
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/admin/add-employee.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name       = trim(req.getParameter("name"));
        String email      = trim(req.getParameter("email"));
        String department = trim(req.getParameter("department"));
        String salaryStr  = trim(req.getParameter("salary"));
        String phone      = trim(req.getParameter("phone"));
        String address    = trim(req.getParameter("address"));
        String username   = trim(req.getParameter("username"));
        String password   = trim(req.getParameter("password"));

        if (name.isEmpty() || email.isEmpty() || department.isEmpty() || salaryStr.isEmpty()
                || phone.isEmpty() || address.isEmpty() || username.isEmpty() || password.isEmpty()) {
            req.setAttribute("error", "All fields are required.");
            req.getRequestDispatcher("/admin/add-employee.jsp").forward(req, resp);
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            req.setAttribute("error", "Please enter a valid email address.");
            req.getRequestDispatcher("/admin/add-employee.jsp").forward(req, resp);
            return;
        }

        if (password.length() < 6) {
            req.setAttribute("error", "Password must be at least 6 characters.");
            req.getRequestDispatcher("/admin/add-employee.jsp").forward(req, resp);
            return;
        }

        try {
            if (employeeDAO.emailExists(email, null)) {
                req.setAttribute("error", "Email address is already in use.");
                req.getRequestDispatcher("/admin/add-employee.jsp").forward(req, resp);
                return;
            }

            if (userDAO.usernameExists(username)) {
                req.setAttribute("error", "Username '" + username + "' is already taken. Please choose another.");
                req.getRequestDispatcher("/admin/add-employee.jsp").forward(req, resp);
                return;
            }

            Employee employee = new Employee();
            employee.setName(name);
            employee.setEmail(email);
            employee.setDepartment(department);
            employee.setSalary(new BigDecimal(salaryStr));
            employee.setPhone(phone);
            employee.setAddress(address);

            int newEmployeeId = employeeDAO.create(employee);
            userDAO.createEmployeeUser(username, password, newEmployeeId);

            // Send welcome email with login credentials (async — won't block response)
            EmailUtil.sendWelcomeEmail(employee, username, password);

            HttpSession session = req.getSession(false);
            if (session != null) {
                session.setAttribute("success", "Employee '" + name + "' added with login: " + username);
            }
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Please enter a valid salary amount.");
            req.getRequestDispatcher("/admin/add-employee.jsp").forward(req, resp);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding employee", e);
            req.setAttribute("error", "Unable to add employee. Please try again later.");
            req.getRequestDispatcher("/admin/add-employee.jsp").forward(req, resp);
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
