package com.fusionfeast.servlet;

import com.fusionfeast.dao.ContactMessageDAO;
import com.fusionfeast.model.ContactMessage;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;


public class ContactServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String name    = trim(req.getParameter("name"));
        String email   = trim(req.getParameter("email"));
        String subject = trim(req.getParameter("subject"));
        String message = trim(req.getParameter("message"));

        if (name.isEmpty() || email.isEmpty() || message.isEmpty()) {
            resp.setStatus(400);
            out.print("{\"success\":false,\"message\":\"Name, email and message are required.\"}");
            return;
        }

        try {
            ContactMessageDAO dao = new ContactMessageDAO();
            int id = dao.insert(new ContactMessage(name, email, subject, message));
            out.print("{\"success\":true,\"messageId\":" + id
                    + ",\"message\":\"Thank you, " + name + "! We will get back to you soon.\"}");
        } catch (SQLException e) {
            getServletContext().log("ContactServlet DB error", e);
            resp.setStatus(500);
            out.print("{\"success\":false,\"message\":\"Could not save message. Try again.\"}");
        }
    }

    private String trim(String s) { return s == null ? "" : s.trim(); }
}
