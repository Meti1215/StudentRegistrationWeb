package com.example.student.servlet;

import com.example.student.util.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String yearStr = req.getParameter("year");

        if (name == null || email == null || yearStr == null || name.isEmpty() || email.isEmpty() || yearStr.isEmpty()) {
            req.setAttribute("error", "All fields are required");
            req.getRequestDispatcher("register.html").forward(req, resp);
            return;
        }

        try {
            int year = Integer.parseInt(yearStr);
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO students (name, email, year) VALUES (?, ?, ?)")) {
                
                stmt.setString(1, name);
                stmt.setString(2, email);
                stmt.setInt(3, year);
                
                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    // Redirect to show all students upon success
                    resp.sendRedirect("show_all");
                } else {
                    req.setAttribute("error", "Registration failed");
                    req.getRequestDispatcher("register.html").forward(req, resp);
                }
            }
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Year must be a number");
            req.getRequestDispatcher("register.html").forward(req, resp);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("register.html").forward(req, resp);
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Just forward to the form if someone hits /register via GET
        req.getRequestDispatcher("register.html").forward(req, resp);
    }
}
