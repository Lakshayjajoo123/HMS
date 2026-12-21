package com.hotel;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String pass = req.getParameter("password");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hotel","root","Tonu567890@");
            PreparedStatement check = con.prepareStatement(
                "SELECT * FROM users WHERE email=?");
            check.setString(1, email);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                res.getWriter().println("<h3 style='color:red;text-align:center;'>Email already exists!</h3>");
            } else {
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users(name,email,password) VALUES(?,?,?)");

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, pass);

                ps.executeUpdate();

                res.sendRedirect("login.html");
            }

        } catch (IOException | ClassNotFoundException | SQLException e) {
        }
    }
}