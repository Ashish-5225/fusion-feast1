package com.fusionfeast.servlet;

import com.fusionfeast.dao.DishDAO;
import com.fusionfeast.dao.ReservationDAO;
import com.fusionfeast.model.Dish;
import com.fusionfeast.model.Reservation;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;


public class AdminServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final DishDAO        dishDAO        = new DishDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Reservation> todaysRes = reservationDAO.getTodaysReservations();
            List<Reservation> allRes    = reservationDAO.getAll();
            List<Dish>        featured  = dishDAO.getFeatured();
            req.setAttribute("todaysReservations", todaysRes);
            req.setAttribute("allReservations",    allRes);
            req.setAttribute("featuredDishes",     featured);
            req.setAttribute("todayCount",         todaysRes.size());
        } catch (SQLException e) {
            getServletContext().log("AdminServlet DB error", e);
            req.setAttribute("dbError", "Failed to load data: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/jsp/admin.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action        = req.getParameter("action");
        String reservationId = req.getParameter("reservationId");
        if (action != null && reservationId != null) {
            try {
                int id = Integer.parseInt(reservationId);
                switch (action) {
                    case "confirm"  -> reservationDAO.updateStatus(id, Reservation.STATUS_CONFIRMED);
                    case "cancel"   -> reservationDAO.cancel(id);
                    case "complete" -> reservationDAO.updateStatus(id, Reservation.STATUS_COMPLETED);
                }
            } catch (Exception e) {
                getServletContext().log("AdminServlet update error", e);
            }
        }
        resp.sendRedirect(req.getContextPath() + "/admin");
    }
}
