package com.fusionfeast.servlet;

import com.fusionfeast.dao.ReservationDAO;
import com.fusionfeast.model.Customer;
import com.fusionfeast.model.Reservation;
import com.fusionfeast.util.EmailService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Locale;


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

        String firstName       = getFirstParam(req, "firstName", "fname");
        String lastName        = getFirstParam(req, "lastName", "lname");
        String email           = sanitize(req.getParameter("email"));
        String phone           = sanitize(req.getParameter("phone"));
        String dateStr         = sanitize(req.getParameter("date"));
        String timeStr         = sanitize(req.getParameter("time"));
        String guestsStr       = sanitize(req.getParameter("guests"));
        String occasion        = sanitize(req.getParameter("occasion"));
        String specialRequests = getFirstParam(req, "specialRequests", "notes", "special_requests");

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
            Time parsedTime = parseTime(timeStr);
            if (parsedTime == null) throw new IllegalArgumentException("Could not parse time: " + timeStr);
            reservation.setReservationTime(parsedTime);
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
                try {
                    EmailService.sendReservationConfirmation(
                            customer.getEmail(),
                            customer.getFullName(),
                            dateStr,
                            timeStr,
                            String.valueOf(guests),
                            occasion,
                            reservationId
                    );
                } catch (Exception e) {
                    getServletContext().log("Failed to send reservation confirmation email", e);
                }
                out.print("{\"success\":true,\"reservationId\":" + reservationId
                        + ",\"message\":\"Reservation confirmed! ID #" + reservationId + "\"}");
            }
        } catch (SQLException e) {
            getServletContext().log("ReservationServlet DB error", e);
            resp.setStatus(500);
            out.print("{\"success\":false,\"message\":\"Database error. Please try again.\"}");
        }
    }

    public static Time parseTime(String timeStr) {
        if (timeStr == null || timeStr.trim().isEmpty()) return null;
        String trimmed = timeStr.trim();
        try {
            if (trimmed.matches("^\\d{1,2}:\\d{2}(:\\d{2})?$")) {
                int firstColon = trimmed.indexOf(":");
                boolean hasSeconds = firstColon != -1 && trimmed.indexOf(":", firstColon + 1) != -1;
                String full = hasSeconds ? trimmed : trimmed + ":00";
                if (full.length() == 7) full = "0" + full;
                return Time.valueOf(full);
            }
            DateTimeFormatter dtf = new DateTimeFormatterBuilder()
                    .parseCaseInsensitive()
                    .appendPattern("[h:mm a][hh:mm a][H:mm][HH:mm]")
                    .toFormatter(Locale.ENGLISH);
            LocalTime lt = LocalTime.parse(trimmed, dtf);
            return Time.valueOf(lt);
        } catch (Exception e) {
            return null;
        }
    }

    private String getFirstParam(HttpServletRequest req, String... names) {
        for (String name : names) {
            String val = req.getParameter(name);
            if (val != null && !val.trim().isEmpty()) {
                return val.trim();
            }
        }
        return "";
    }

    private String sanitize(String s) { return s == null ? "" : s.trim(); }
    private boolean isEmpty(String s)  { return s == null || s.trim().isEmpty(); }
}
