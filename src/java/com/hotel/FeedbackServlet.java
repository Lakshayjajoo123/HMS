package com.hotel;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;

@WebServlet("/feedback")
public class FeedbackServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            res.sendRedirect("login.html");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        String msg = req.getParameter("message");

        if (msg == null || msg.trim().isEmpty()) {
            res.getWriter().println("Feedback cannot be empty.");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hotel",
                "root",
                "Tonu567890@");

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO feedback(user_id, message) VALUES(?, ?)");

            ps.setInt(1, userId);
            ps.setString(2, msg);

            ps.executeUpdate();

            res.sendRedirect("feedbacksuccess.html");

            ps.close();
            con.close();

        } catch (Exception e) {
            res.getWriter().println("Error: " + e.getMessage());
        }
    }
}