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

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @EJB
    private AuctionManager auctionManager;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JsonObject json = Json.createReader(req.getReader()).readObject();
        String username = json.getString("username");
        String password = json.getString("password");

        boolean valid = auctionManager.validateUser(username, password);

        resp.setContentType("application/json");
        if (valid) {
            // In a real app, you would create an HTTP session
            req.getSession().setAttribute("user", username);
            resp.getWriter().write(Json.createObjectBuilder()
                    .add("status", "success")
                    .build().toString());
        } else {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write(Json.createObjectBuilder()
                    .add("status", "error")
                    .add("message", "Invalid username or password.")
                    .build().toString());
        }
    }
}