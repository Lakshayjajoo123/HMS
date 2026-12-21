package com.hotel;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@WebServlet("/bookRoom")
public class BookingServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            res.sendRedirect("login.html");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String room = req.getParameter("room_type");
        String checkin = req.getParameter("checkin_date");
        String checkout = req.getParameter("checkout_date");

        if (name == null || email == null || room == null ||
            checkin == null || checkout == null ||
            name.trim().isEmpty() || email.trim().isEmpty() ||
            room.trim().isEmpty() || checkin.trim().isEmpty() ||
            checkout.trim().isEmpty()) {

            res.getWriter().println(
                "<h3 style='color:red;text-align:center;'>All fields are required.</h3>"
            );
            return;
        }

        double pricePerDay;

        if (room.equalsIgnoreCase("Deluxe")) {
            pricePerDay = 2000;
        } else if (room.equalsIgnoreCase("Suite")) {
            pricePerDay = 4000;
        } else if (room.equalsIgnoreCase("Luxury")) {
            pricePerDay = 6000;
        } else {
            res.getWriter().println(
                "<h3 style='color:red;text-align:center;'>Invalid room type.</h3>"
            );
            return;
        }

        try {
            LocalDate checkinDate = LocalDate.parse(checkin);
            LocalDate checkoutDate = LocalDate.parse(checkout);

            long days = ChronoUnit.DAYS.between(checkinDate, checkoutDate);

            if (days <= 0) {
                res.getWriter().println(
                    "<h3 style='color:red;text-align:center;'>Invalid date selection.</h3>"
                );
                return;
            }

            double totalAmount = pricePerDay * days;

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hotel",
                "root",
                "Tonu567890@"
            );

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO booking(user_id, name, email, room, checkin_date, checkout_date) VALUES(?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );

            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.setString(4, room);
            ps.setString(5, checkin);
            ps.setString(6, checkout);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                ResultSet rs = ps.getGeneratedKeys();

                if (rs.next()) {

                    int bookingId = rs.getInt(1);

                    res.sendRedirect(
                        "payment.html?amount=" + totalAmount
                        + "&room=" + room
                        + "&days=" + days
                        + "&bookingId=" + bookingId
                    );

                    return;
                }
            }

            res.getWriter().println("<h3 style='color:red;'>Booking failed.</h3>");

        } catch (Exception e) {
            res.getWriter().println(
                "<h3 style='color:red;'>Error: " + e.getMessage() + "</h3>"
            );
        }
    }
}