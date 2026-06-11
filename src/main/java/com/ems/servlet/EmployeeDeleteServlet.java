package com.ems.servlet;

import com.ems.dao.EmployeeDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "EmployeeDeleteServlet", urlPatterns = {"/admin/delete"})
public class EmployeeDeleteServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(EmployeeDeleteServlet.class.getName());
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
            employeeDAO.delete(id);
            req.setAttribute("success", "Employee deleted successfully!");
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Invalid employee ID.");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting employee", e);
            req.setAttribute("error", "Unable to delete employee. Please try again later.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
    }
}
