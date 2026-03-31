package lk.jiat.assignment.web.servlet;

import jakarta.ejb.EJB;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.jiat.assignment.ejb.bean.AuctionManager;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @EJB
    private AuctionManager auctionManager;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JsonObject json = Json.createReader(req.getReader()).readObject();
        String username = json.getString("username");
        String password = json.getString("password");
        String fullName = json.getString("fullName"); // Get the new field

        boolean success = auctionManager.registerUser(username, password, fullName);

        resp.setContentType("application/json");
        if (success) {
            resp.getWriter().write(Json.createObjectBuilder()
                    .add("status", "success")
                    .build().toString());
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(Json.createObjectBuilder()
                    .add("status", "error")
                    .add("message", "Username already exists.")
                    .build().toString());
        }
    }
}