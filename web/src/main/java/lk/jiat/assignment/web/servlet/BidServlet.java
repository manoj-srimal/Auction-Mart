package lk.jiat.assignment.web.servlet;

import jakarta.ejb.EJB;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lk.jiat.assignment.ejb.bean.BidProcessor;

import java.io.IOException;
import java.util.Map;

@WebServlet("/bid")
public class BidServlet extends HttpServlet {

    @EJB
    private BidProcessor bidProcessor;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        // Step 1: Get the current session. Do not create a new one.
        HttpSession session = req.getSession(false);

        // Step 2: Check if user is logged in by looking at the session.
        if (session == null || session.getAttribute("user") == null) {
            // If not logged in, send an "Unauthorized" error and stop.
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write(Json.createObjectBuilder()
                    .add("status", "error")
                    .add("message", "You must be logged in to place a bid.")
                    .build().toString());
            return; // Stop processing the request
        }

        // Step 3: Get the user's name securely from the session.
        String user = (String) session.getAttribute("user");

        // Step 4: Get the bid amount from the JSON request body.
        JsonObject json = Json.createReader(req.getReader()).readObject();
        double amount = json.getJsonNumber("amount").doubleValue();

        // Step 5: Call the EJB with the secure user name and amount.
        Map<String, String> result = bidProcessor.placeBid(amount, user);

        // Step 6: Send the result back to the frontend.
        if ("success".equals(result.get("status"))) {
            resp.getWriter().write(Json.createObjectBuilder(result).build().toString());
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(Json.createObjectBuilder(result).build().toString());
        }
    }
}