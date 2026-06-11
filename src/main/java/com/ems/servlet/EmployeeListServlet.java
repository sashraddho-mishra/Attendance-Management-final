package com.ems.servlet;

import com.ems.dao.EmployeeDAO;
import com.ems.model.Employee;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "EmployeeListServlet", urlPatterns = {"/admin/dashboard"})
public class EmployeeListServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(EmployeeListServlet.class.getName());
    private static final int PAGE_SIZE = 5;
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Flash message from redirect
        HttpSession session = req.getSession(false);
        if (session != null) {
            String flash = (String) session.getAttribute("success");
            if (flash != null) {
                req.setAttribute("success", flash);
                session.removeAttribute("success");
            }
        }

        // Sorting params
        String sortCol   = req.getParameter("sort")  != null ? req.getParameter("sort")  : "name";
        String sortOrder = req.getParameter("order") != null ? req.getParameter("order") : "ASC";

        // Toggle order for next click
        String nextOrder = "ASC".equalsIgnoreCase(sortOrder) ? "DESC" : "ASC";

        // Pagination params
        int page = 1;
        try {
            String p = req.getParameter("page");
            if (p != null) page = Math.max(1, Integer.parseInt(p));
        } catch (NumberFormatException ignored) {}

        try {
            int totalRecords = employeeDAO.countAll();
            int totalPages   = (int) Math.ceil((double) totalRecords / PAGE_SIZE);
            if (totalPages == 0) totalPages = 1;
            if (page > totalPages) page = totalPages;

            int offset = (page - 1) * PAGE_SIZE;
            List<Employee> employees = employeeDAO.findPaginated(sortCol, sortOrder, offset, PAGE_SIZE);

            req.setAttribute("employees",    employees);
            req.setAttribute("currentPage",  page);
            req.setAttribute("totalPages",   totalPages);
            req.setAttribute("totalRecords", totalRecords);
            req.setAttribute("sort",         sortCol);
            req.setAttribute("order",        sortOrder);
            req.setAttribute("nextOrder",    nextOrder);
            req.setAttribute("pageSize",     PAGE_SIZE);

            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading employees", e);
            req.setAttribute("error", "Unable to load employee records.");
            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        }
    }
}
