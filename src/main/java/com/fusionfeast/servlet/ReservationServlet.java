package com.fusionfeast.servlet;

import com.fusionfeast.dao.ReservationDAO;
import com.fusionfeast.model.Customer;
import com.fusionfeast.model.Reservation;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;


public class ReservationServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ReservationDAO reservationDAO = new ReservationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/index.html");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String firstName       = sanitize(req.getParameter("firstName"));
        String lastName        = sanitize(req.getParameter("lastName"));
        String email           = sanitize(req.getParameter("email"));
        String phone           = sanitize(req.getParameter("phone"));
        String dateStr         = sanitize(req.getParameter("date"));
        String timeStr         = sanitize(req.getParameter("time"));
        String guestsStr       = sanitize(req.getParameter("guests"));
        String occasion        = sanitize(req.getParameter("occasion"));
        String specialRequests = sanitize(req.getParameter("specialRequests"));

        if (isEmpty(firstName) || isEmpty(email) || isEmpty(dateStr) || isEmpty(timeStr)) {
            resp.setStatus(400);
            out.print("{\"success\":false,\"message\":\"Required fields are missing.\"}");
            return;
        }
        if (!email.matches("^[\\w.%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            resp.setStatus(400);
            out.print("{\"success\":false,\"message\":\"Invalid email address.\"}");
            return;
        }

        int guests = 2;
        try { guests = Integer.parseInt(guestsStr.replaceAll("[^0-9]", "")); }
        catch (NumberFormatException ignored) {}

        Customer customer = new Customer(firstName, lastName, email, phone);

        Reservation reservation = new Reservation();
        try {
            reservation.setReservationDate(Date.valueOf(dateStr));
            reservation.setReservationTime(Time.valueOf(timeStr + ":00"));
        } catch (IllegalArgumentException e) {
            resp.setStatus(400);
            out.print("{\"success\":false,\"message\":\"Invalid date or time format.\"}");
            return;
        }

        reservation.setGuestCount     (guests);
        reservation.setOccasion       (occasion);
        reservation.setSpecialRequests(specialRequests);

        try {
            int reservationId = reservationDAO.create(reservation, customer);
            if (reservationId == -1) {
                resp.setStatus(409);
                out.print("{\"success\":false,\"message\":\"No tables available for that slot.\"}");
            } else {
                out.print("{\"success\":true,\"reservationId\":" + reservationId
                        + ",\"message\":\"Reservation confirmed! ID #" + reservationId + "\"}");
            }
        } catch (SQLException e) {
            getServletContext().log("ReservationServlet DB error", e);
            resp.setStatus(500);
            out.print("{\"success\":false,\"message\":\"Database error. Please try again.\"}");
        }
    }

    private String sanitize(String s) { return s == null ? "" : s.trim(); }
    private boolean isEmpty(String s)  { return s == null || s.trim().isEmpty(); }
}
