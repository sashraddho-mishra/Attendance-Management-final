package com.ems.dao;

import com.ems.model.Employee;
import com.ems.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EmployeeDAO {
    private static final Set<String> ALLOWED_SORT_COLUMNS = new HashSet<>();

    static {
        ALLOWED_SORT_COLUMNS.add("name");
        ALLOWED_SORT_COLUMNS.add("department");
        ALLOWED_SORT_COLUMNS.add("salary");
        ALLOWED_SORT_COLUMNS.add("id");
        ALLOWED_SORT_COLUMNS.add("email");
    }

    public List<Employee> findPaginated(String sortColumn, String sortOrder, int offset, int pageSize) throws SQLException {
        String column = sanitizeSortColumn(sortColumn);
        String order = "DESC".equalsIgnoreCase(sortOrder) ? "DESC" : "ASC";
        String sql = "SELECT id, name, email, department, salary, phone, address, created_at, updated_at "
                + "FROM employees ORDER BY " + column + " " + order + " LIMIT ? OFFSET ?";

        List<Employee> employees = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapRow(rs));
                }
            }
        }
        return employees;
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM employees";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public Employee findById(int id) throws SQLException {
        String sql = "SELECT id, name, email, department, salary, phone, address, created_at, updated_at FROM employees WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int create(Employee employee) throws SQLException {
        String sql = "INSERT INTO employees (name, email, department, salary, phone, address) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, employee.getName());
            ps.setString(2, employee.getEmail());
            ps.setString(3, employee.getDepartment());
            ps.setBigDecimal(4, employee.getSalary());
            ps.setString(5, employee.getPhone());
            ps.setString(6, employee.getAddress());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Creating employee failed, no rows affected.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    employee.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Creating employee failed, no ID obtained.");
    }

    public boolean update(Employee employee) throws SQLException {
        String sql = "UPDATE employees SET name=?, email=?, department=?, salary=?, phone=?, address=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, employee.getName());
            ps.setString(2, employee.getEmail());
            ps.setString(3, employee.getDepartment());
            ps.setBigDecimal(4, employee.getSalary());
            ps.setString(5, employee.getPhone());
            ps.setString(6, employee.getAddress());
            ps.setInt(7, employee.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean emailExists(String email, Integer excludeId) throws SQLException {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM employees WHERE email = ?"
                : "SELECT COUNT(*) FROM employees WHERE email = ? AND id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setId(rs.getInt("id"));
        e.setName(rs.getString("name"));
        e.setEmail(rs.getString("email"));
        e.setDepartment(rs.getString("department"));
        e.setSalary(rs.getBigDecimal("salary"));
        e.setPhone(rs.getString("phone"));
        e.setAddress(rs.getString("address"));
        e.setCreatedAt(rs.getTimestamp("created_at"));
        e.setUpdatedAt(rs.getTimestamp("updated_at"));
        return e;
    }

    private String sanitizeSortColumn(String sortColumn) {
        if (sortColumn == null || !ALLOWED_SORT_COLUMNS.contains(sortColumn.toLowerCase())) {
            return "name";
        }
        return sortColumn.toLowerCase();
    }
}
