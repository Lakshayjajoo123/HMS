package com.hotel;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;

@WebServlet("/payment")
public class PaymentServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        String amountStr = req.getParameter("amount");
        String bookingIdStr = req.getParameter("bookingId");

        // Validate Amount
        if (amountStr == null || amountStr.trim().isEmpty()) {
            out.println("<h3 style='color:red;text-align:center;'>Invalid Amount!</h3>");
            out.println("<div style='text-align:center;'><a href='bookingPage'>Go Back</a></div>");
            return;
        }

        // Validate Booking ID
        if (bookingIdStr == null || bookingIdStr.trim().isEmpty()) {
            out.println("<h3 style='color:red;text-align:center;'>Booking ID Missing!</h3>");
            out.println("<div style='text-align:center;'><a href='bookingPage'>Go Back</a></div>");
            return;
        }

        double amount;
        int bookingId;

        try {
            amount = Double.parseDouble(amountStr);
            bookingId = Integer.parseInt(bookingIdStr);

        } catch (NumberFormatException e) {
            out.println("<h3 style='color:red;text-align:center;'>Invalid Numeric Data!</h3>");
            out.println("<div style='text-align:center;'><a href='bookingPage'>Go Back</a></div>");
            return;
        }

        if (amount <= 0) {
            out.println("<h3 style='color:red;text-align:center;'>Amount must be greater than 0!</h3>");
            out.println("<div style='text-align:center;'><a href='bookingPage'>Go Back</a></div>");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/hotel",
                    "root",
                    "Tonu567890@"
            );

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO payments(booking_id, amount, status) VALUES (?, ?, ?)"
            );

            ps.setInt(1, bookingId);
            ps.setDouble(2, amount);
            ps.setString(3, "SUCCESS");

            int rows = ps.executeUpdate();

            if (rows > 0) {

                out.println("<!DOCTYPE html>");
                out.println("<html><head><title>Payment Success</title>");
                out.println("<style>");
                out.println("body{font-family:Arial;background:#f4f4f4;text-align:center;padding-top:100px;}");
                out.println(".box{background:white;padding:40px;border-radius:12px;display:inline-block;box-shadow:0 0 15px rgba(0,0,0,0.1);}");
                out.println("h2{color:green;}");
                out.println("a{display:inline-block;margin-top:20px;padding:12px 20px;background:#b8860b;color:white;text-decoration:none;border-radius:6px;}");
                out.println("</style></head><body>");

                out.println("<div class='box'>");
                out.println("<h2>✅ Payment Successful!</h2>");
                out.println("<p><strong>Booking ID:</strong> " + bookingId + "</p>");
                out.println("<p><strong>Amount Paid:</strong> ₹" + amount + "</p>");
                out.println("<p>Thank you for booking with Hotel Orchid.</p>");
                out.println("<a href='feedback.html'>Give Feedback</a>");
                out.println("</div>");

                out.println("</body></html>");

            } else {
                out.println("<h3 style='color:red;text-align:center;'>Payment Failed!</h3>");
            }

            ps.close();
            con.close();

        } catch (ClassNotFoundException | SQLException e) {
            out.println("<h3 style='color:red;text-align:center;'>Database Error: "
                    + e.getMessage() + "</h3>");
        }
    }
}