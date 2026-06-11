package com.ems.servlet;

import com.ems.dao.EmployeeDAO;
import com.ems.model.Employee;
import com.ems.util.EmailUtil;
import com.ems.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "EmployeeUpdateServlet", urlPatterns = {"/admin/edit"})
public class EmployeeUpdateServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(EmployeeUpdateServlet.class.getName());
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            Employee employee = employeeDAO.findById(id);
            if (employee == null) {
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
                return;
            }
            req.setAttribute("employee", employee);
            req.getRequestDispatcher("/admin/edit-employee.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading employee for edit", e);
            req.setAttribute("error", "Unable to load employee details.");
            req.getRequestDispatcher("/admin/edit-employee.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = trim(req.getParameter("id"));
        String name = trim(req.getParameter("name"));
        String email = trim(req.getParameter("email"));
        String department = trim(req.getParameter("department"));
        String salaryStr = trim(req.getParameter("salary"));
        String phone = trim(req.getParameter("phone"));
        String address = trim(req.getParameter("address"));

        if (idStr.isEmpty() || name.isEmpty() || email.isEmpty() || department.isEmpty() || salaryStr.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            req.setAttribute("error", "All fields are required.");
            doGet(req, resp);
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            req.setAttribute("error", "Please enter a valid email address.");
            doGet(req, resp);
            return;
        }

        try {
            int id = Integer.parseInt(idStr);

            if (employeeDAO.emailExists(email, id)) {
                req.setAttribute("error", "Email address is already in use.");
                doGet(req, resp);
                return;
            }

            Employee employee = new Employee();
            employee.setId(id);
            employee.setName(name);
            employee.setEmail(email);
            employee.setDepartment(department);
            employee.setSalary(new BigDecimal(salaryStr));
            employee.setPhone(phone);
            employee.setAddress(address);

            employeeDAO.update(employee);

            // Send profile-updated notification email (async — won't block response)
            EmailUtil.sendUpdateEmail(employee);

            req.setAttribute("success", "Employee updated successfully!");
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Please enter a valid salary amount.");
            doGet(req, resp);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating employee", e);
            req.setAttribute("error", "Unable to update employee. Please try again later.");
            doGet(req, resp);
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
