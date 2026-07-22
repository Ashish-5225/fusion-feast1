package com.fusionfeast.servlet;

import com.fusionfeast.dao.DishDAO;
import com.fusionfeast.model.Dish;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;


public class MenuServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final DishDAO dishDAO = new DishDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = resp.getWriter();

        String category = req.getParameter("category");

        try {
            List<Dish> dishes = (category == null || category.equalsIgnoreCase("all"))
                    ? dishDAO.getAvailableMenu()
                    : dishDAO.getByCategory(category);
            out.print(toJsonArray(dishes));
        } catch (SQLException e) {
            getServletContext().log("MenuServlet DB error", e);
            resp.setStatus(500);
            out.print("{\"error\":\"Could not load menu.\"}");
        }
    }

    private String toJsonArray(List<Dish> dishes) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < dishes.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(dishes.get(i)));
        }
        return sb.append("]").toString();
    }

    private String toJson(Dish d) {
        return "{"
            + "\"dishId\":"          + d.getDishId()                    + ","
            + "\"category\":"        + js(d.getCategoryName())           + ","
            + "\"name\":"            + js(d.getName())                   + ","
            + "\"description\":"     + js(d.getDescription())            + ","
            + "\"price\":"           + d.getPrice()                      + ","
            + "\"priceFormatted\":"  + js(d.getFormattedPrice())         + ","
            + "\"icon\":"            + js(d.getIcon())                   + ","
            + "\"tag\":"             + js(d.getTag())                    + ","
            + "\"tagLabel\":"        + js(d.getTagLabel())               + ","
            + "\"featured\":"        + d.isFeatured()                    + ","
            + "\"calories\":"        + (d.getCalories() != null ? d.getCalories() : "null")
            + "}";
    }

    private String js(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\")
                       .replace("\"", "\\\"")
                       .replace("\n", "\\n")
                       .replace("\r", "\\r")
                       .replace("\t", "\\t")
               + "\"";
    }
}
