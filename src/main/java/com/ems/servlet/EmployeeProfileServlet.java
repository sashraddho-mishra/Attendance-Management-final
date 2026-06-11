package com.ems.servlet;

import com.ems.dao.EmployeeDAO;
import com.ems.model.Employee;
import com.ems.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "EmployeeProfileServlet", urlPatterns = {"/employee/profile"})
public class EmployeeProfileServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(EmployeeProfileServlet.class.getName());
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");

        if (user == null || user.getEmployeeId() == null) {
            req.setAttribute("error", "No employee profile linked to your account.");
            req.getRequestDispatcher("/employee/profile.jsp").forward(req, resp);
            return;
        }

        try {
            Employee employee = employeeDAO.findById(user.getEmployeeId());
            if (employee == null) {
                req.setAttribute("error", "Employee profile not found.");
            } else {
                req.setAttribute("employee", employee);
            }
            req.getRequestDispatcher("/employee/profile.jsp").forward(req, resp);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading profile", e);
            req.setAttribute("error", "Unable to load profile. Please try again later.");
            req.getRequestDispatcher("/employee/profile.jsp").forward(req, resp);
        }
    }
}
